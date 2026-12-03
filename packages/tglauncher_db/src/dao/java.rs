use sqlx::SqlitePool;

use crate::DbError;
use crate::models::JavaVersionRow;

#[allow(clippy::too_many_arguments)]
pub async fn insert(
    pool: &SqlitePool,
    absolute_path: &str,
    major: u32,
    version: &str,
    vendor: &str,
    os_arch: &str,
    is_jdk: bool,
    probe_version: u32,
) -> Result<JavaVersionRow, DbError> {
    sqlx::query_as!(
        JavaVersionRow,
        r#"
		INSERT INTO java_versions (absolute_path, major, version, vendor, os_arch, is_jdk, probe_version)
		VALUES (?, ?, ?, ?, ?, ?, ?)
		ON CONFLICT(absolute_path) DO UPDATE SET
			major = excluded.major,
			version = excluded.version,
			vendor = excluded.vendor,
			os_arch = excluded.os_arch,
			is_jdk = excluded.is_jdk,
			probe_version = excluded.probe_version
		RETURNING absolute_path, major, version, vendor, os_arch, is_jdk as "is_jdk: bool", probe_version
		"#,
        absolute_path,
        i64::from(major),
        version,
        vendor,
        os_arch,
        is_jdk,
        i64::from(probe_version),
    )
    .fetch_one(pool)
    .await
    .map_err(Into::into)
}

pub async fn get_by_path(
    pool: &SqlitePool,
    absolute_path: &str,
) -> Result<Option<JavaVersionRow>, DbError> {
    let row = sqlx::query_as!(
        JavaVersionRow,
        r#"
        SELECT absolute_path, major, version, vendor, os_arch, is_jdk as "is_jdk: bool", probe_version
        FROM java_versions
        WHERE absolute_path = ?
        "#,
        absolute_path,
    )
    .fetch_optional(pool)
    .await?;

    Ok(row)
}

pub async fn get_latest_by_major(
    pool: &SqlitePool,
    major: u32,
) -> Result<Option<JavaVersionRow>, DbError> {
    // `version` is a TEXT column ("21.0.10"), so letting SQLite do
    // `ORDER BY version DESC` sorts lexicographically and picks 21.0.9 over
    // 21.0.10 - it can silently install an outdated patch. A handful of rows are
    // stored per major, so they are compared here with numeric components
    // (see [`is_newer_version`]) through the runtime query API, which also keeps
    // the .sqlx query cache untouched.
    let rows = sqlx::query_as::<_, JavaVersionRow>(
        r#"
        SELECT absolute_path, major, version, vendor, os_arch, is_jdk, probe_version
        FROM java_versions
        WHERE major = ?
        "#,
    )
    .bind(i64::from(major))
    .fetch_all(pool)
    .await?;

    Ok(rows
        .into_iter()
        .max_by(|left, right| compare_versions(&left.version, &right.version)))
}

/// Numeric components of a Java version string: `21.0.10+9` -> [21, 0, 10, 9],
/// `1.8.0_402` -> [1, 8, 0, 402]. Anything that is not a digit separates parts.
#[must_use]
pub fn version_components(version: &str) -> Vec<u64> {
    version
        .split(|ch: char| !ch.is_ascii_digit())
        .filter(|part| !part.is_empty())
        .map(|part| part.parse::<u64>().unwrap_or(0))
        .collect()
}

/// Compares two version strings component by component, padding the shorter one
/// with zeros so `21` == `21.0.0` and `21.0.10` > `21.0.9`.
#[must_use]
pub fn compare_versions(left: &str, right: &str) -> std::cmp::Ordering {
    let (left, right) = (version_components(left), version_components(right));
    let len = left.len().max(right.len());
    for index in 0..len {
        let ordering = left
            .get(index)
            .copied()
            .unwrap_or(0)
            .cmp(&right.get(index).copied().unwrap_or(0));
        if ordering != std::cmp::Ordering::Equal {
            return ordering;
        }
    }
    std::cmp::Ordering::Equal
}

/// `true` when `candidate` is a strictly newer version than `installed`.
#[must_use]
pub fn is_newer_version(candidate: &str, installed: &str) -> bool {
    compare_versions(candidate, installed) == std::cmp::Ordering::Greater
}

#[cfg(test)]
mod version_tests {
    use super::{compare_versions, is_newer_version, version_components};
    use std::cmp::Ordering;

    #[test]
    fn reads_numeric_components() {
        assert_eq!(version_components("21.0.10"), [21, 0, 10]);
        assert_eq!(version_components("21"), [21]);
        assert_eq!(version_components("21.0.10+9"), [21, 0, 10, 9]);
        assert_eq!(version_components("1.8.0_402"), [1, 8, 0, 402]);
        assert_eq!(version_components("garbage"), Vec::<u64>::new());
    }

    #[test]
    fn ten_is_newer_than_nine() {
        assert!(is_newer_version("21.0.10", "21.0.9"));
        assert!(!is_newer_version("21.0.9", "21.0.10"));
        assert!(!is_newer_version("21.0.10", "21.0.10"));
    }

    #[test]
    fn missing_components_count_as_zero() {
        assert_eq!(compare_versions("21", "21.0.0"), Ordering::Equal);
        assert!(is_newer_version("21.0.1", "21"));
        assert!(!is_newer_version("21", "21.0.1"));
    }

    #[test]
    fn seven_way_longer_versions_still_order() {
        assert!(is_newer_version("17.0.99", "17.0.98"));
        assert!(is_newer_version("21.0.10.1", "21.0.10"));
    }
}

pub async fn delete_by_path(pool: &SqlitePool, absolute_path: &str) -> Result<(), DbError> {
    let mut tx = pool.begin().await?;

    sqlx::query!(
        r#"
        UPDATE setting_profiles SET java_path = NULL WHERE java_path = ?
        "#,
        absolute_path,
    )
    .execute(&mut *tx)
    .await?;

    sqlx::query!(
        r#"
        DELETE FROM java_versions WHERE absolute_path = ?
        "#,
        absolute_path,
    )
    .execute(&mut *tx)
    .await?;

    tx.commit().await?;
    Ok(())
}

pub async fn list_all(pool: &SqlitePool) -> Result<Vec<JavaVersionRow>, DbError> {
    // Same TEXT-sorting caveat as in [`get_latest_by_major`] for the `version`
    // column: the ordering that reaches the UI has to be numeric, so it is done
    // here instead of in the query. The offline query cache would have to be
    // regenerated for a new statement (`cargo sqlx prepare` needs a live
    // database), so the runtime API is used instead; `JavaVersionRow` derives
    // `FromRow` and the columns match `get_latest_by_major`.
    let mut rows = sqlx::query_as::<_, JavaVersionRow>(
        r#"
        SELECT absolute_path, major, version, vendor, os_arch, is_jdk, probe_version
        FROM java_versions
        "#,
    )
    .fetch_all(pool)
    .await?;

    rows.sort_by(|left, right| {
        right
            .major
            .cmp(&left.major)
            .then_with(|| compare_versions(&right.version, &left.version))
    });

    Ok(rows)
}

#[cfg(test)]
mod tests {
    use super::*;

    #[tokio::test]
    async fn delete_clears_profile_reference() {
        let pool = SqlitePool::connect("sqlite::memory:")
            .await
            .expect("in-memory sqlite");
        sqlx::migrate!().run(&pool).await.expect("migrations run");

        insert(&pool, "/jdk/bin/java", 21, "21.0.1", "Zulu", "x64", true, 1)
            .await
            .expect("insert java");
        sqlx::query("INSERT INTO setting_profiles (name, java_path) VALUES ('p', '/jdk/bin/java')")
            .execute(&pool)
            .await
            .expect("insert profile");

        delete_by_path(&pool, "/jdk/bin/java")
            .await
            .expect("delete despite profile reference");

        let java_path: Option<String> =
            sqlx::query_scalar("SELECT java_path FROM setting_profiles WHERE name = 'p'")
                .fetch_one(&pool)
                .await
                .expect("profile kept");
        assert_eq!(java_path, None);
        assert!(get_by_path(&pool, "/jdk/bin/java").await.unwrap().is_none());
    }
}
