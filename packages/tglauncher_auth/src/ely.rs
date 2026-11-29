//! ely.by alternative-auth-server sign-in (username + password against the
//! ely.by authserver, Yggdrasil-style). The returned access token is a real
//! session token for ely.by-compatible servers.

use chrono::{Duration, Utc};
use serde::Deserialize;
use uuid::Uuid;

use super::data::{AccountKind, MinecraftAccount};
use super::error::{AuthError, AuthResult};
use crate::offline::validate_offline_username;

pub const ELY_AUTHSERVER_URL: &str = "https://authserver.ely.by/authserver";

#[derive(Debug, Deserialize)]
struct ElyProfile {
    id: String,
    name: String,
}

#[derive(Debug, Deserialize)]
struct ElyAuthResponse {
    access_token: String,
    selected_profile: ElyProfile,
}

#[derive(Debug, Deserialize)]
struct ElyErrorResponse {
    error: Option<String>,
    error_message: Option<String>,
}

/// Signs in against ely.by and returns a ready-to-store account.
#[tracing::instrument(level = "debug", skip(client, password))]
pub async fn ely_by_login(
    client: &reqwest::Client,
    username: &str,
    password: &str,
) -> AuthResult<MinecraftAccount> {
    validate_offline_username(username)?;

    let client_token = Uuid::new_v4().to_string();
    let res = client
        .post(format!("{ELY_AUTHSERVER_URL}/authenticate"))
        .header("Accept", "application/json")
        .header("Content-Type", "application/json")
        .json(&serde_json::json!({
            "username": username,
            "password": password,
            "clientToken": client_token,
            "requestUser": true,
        }))
        .send()
        .await
        .map_err(|err| AuthError::ElyLogin {
            status: 0,
            message: err.to_string(),
        })?;

    let status = res.status();
    if !status.is_success() {
        let message = res
            .json::<ElyErrorResponse>()
            .await
            .ok()
            .and_then(|body| body.error_message.or(body.error))
            .unwrap_or_else(|| format!("HTTP {status}"));
        return Err(AuthError::ElyLogin {
            status: status.as_u16(),
            message,
        });
    }

    let body: ElyAuthResponse = res.json().await.map_err(|err| AuthError::ElyLogin {
        status: status.as_u16(),
        message: err.to_string(),
    })?;

    let id = Uuid::parse_str(&body.selected_profile.id).map_err(|_| AuthError::ElyLogin {
        status: status.as_u16(),
        message: format!("ely.by returned an invalid profile id: {}", body.selected_profile.id),
    })?;

    tracing::info!(username = %body.selected_profile.name, "ely.by sign-in succeeded");
    Ok(MinecraftAccount {
        id,
        username: body.selected_profile.name,
        access_token: body.access_token,
        refresh_token: client_token,
        expires: Utc::now() + Duration::days(30),
        kind: AccountKind::Ely,
        signed_out: false,
    })
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn ely_url_is_the_public_authserver() {
        assert_eq!(ELY_AUTHSERVER_URL, "https://authserver.ely.by/authserver");
    }
}
