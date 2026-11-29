use freya::prelude::*;
use freya::query::{MutationCapability, MutationStateData, UseMutation};
use tglauncher_auth::MinecraftAccount;

use crate::components::{Avatar, Button, Icon, IconType, TextInput, use_microsoft_login};
use crate::hooks::{
    AddElyAccountKeys, AddOfflineAccountKeys, mutation_is_running, try_default_account,
    use_add_ely_account, use_add_offline_account, use_current_account,
};
use crate::i18n::t;
use crate::routes::Route;
use crate::theme::{colors, text_size};
use crate::view::onboarding::{
    onboarding_illustration, onboarding_nav, onboarding_page, step_heading,
};

#[derive(PartialEq)]
pub struct OnboardingAccount;

impl Component for OnboardingAccount {
    fn render(&self) -> impl IntoElement {
        let account_query = use_current_account();
        let msa = use_microsoft_login();
        let add_offline = use_add_offline_account();
        let add_ely = use_add_ely_account();

        let account = try_default_account(&account_query);
        let has_account = account.is_some();

        let mut offline_open = use_state(|| false);
        let mut ely_open = use_state(|| false);
        let mut offline_name = use_state(String::new);
        let mut ely_user = use_state(String::new);
        let mut ely_pass = use_state(String::new);

        let offline_running = mutation_is_running(&add_offline);
        let ely_running = mutation_is_running(&add_ely);
        let offline_error = mutation_err_text(&add_offline);
        let ely_error = mutation_err_text(&add_ely);

        let on_add_offline = move |_| {
            let name = offline_name.peek().trim().to_string();
            if !name.is_empty() {
                add_offline.mutate(AddOfflineAccountKeys { username: name });
            }
        };
        let on_add_ely = move |_| {
            let user = ely_user.peek().trim().to_string();
            let pass = ely_pass.peek().clone();
            if !user.is_empty() && !pass.is_empty() {
                add_ely.mutate(AddElyAccountKeys {
                    username: user,
                    password: pass,
                });
            }
        };

        let content = rect()
            .vertical()
            .width(Size::fill())
            .spacing(24.)
            .child(step_heading(
                t("tglauncher.onboarding.account.title"),
                t("tglauncher.onboarding.account.subtitle"),
            ))
            .child(match &account {
                Some(account) => account_preview(account).into_element(),
                None => login_card(
                    msa.pending,
                    msa.error.clone(),
                    {
                        let start = msa.clone();
                        move |_| start.start()
                    },
                    offline_open,
                    ely_open,
                    offline_name,
                    ely_user,
                    ely_pass,
                    offline_running,
                    ely_running,
                    offline_error,
                    ely_error,
                    on_add_offline,
                    on_add_ely,
                )
                .into_element(),
            })
            .into_element();

        let page = onboarding_page(
            onboarding_illustration(IconType::OnboardingAccount),
            content,
            onboarding_nav(
                Some(Route::OnboardingLanguage {}),
                Route::OnboardingBundlePicker {},
                has_account,
            ),
        );

        rect()
            .width(Size::fill())
            .height(Size::fill())
            .child(page)
            .maybe_child(msa.popup())
    }
}

fn account_preview(account: &MinecraftAccount) -> impl IntoElement {
    let kind_label = match account.kind {
        tglauncher_auth::AccountKind::Microsoft => t("tglauncher.onboarding.account.kind_microsoft"),
        tglauncher_auth::AccountKind::Offline => t("tglauncher.onboarding.account.kind_offline"),
        tglauncher_auth::AccountKind::Ely => t("tglauncher.onboarding.account.kind_ely"),
    };
    rect()
        .horizontal()
        .width(Size::fill())
        .spacing(24.)
        .child(
            rect()
                .horizontal()
                .spacing(12.)
                .cross_align(Alignment::Center)
                .child(
                    Avatar::new(account.id.to_string())
                        .width(Size::px(48.))
                        .height(Size::px(48.)),
                )
                .child(
                    rect()
                        .vertical()
                        .spacing(4.)
                        .child(
                            label()
                                .text(account.username.clone())
                                .font_size(text_size(16.))
                                .font_weight(FontWeight::SEMI_BOLD)
                                .color(colors::fg_primary()),
                        )
                        .child(
                            label()
                                .text(kind_label)
                                .font_size(text_size(12.))
                                .color(colors::fg_secondary()),
                        ),
                ),
        )
        .into_element()
}

#[allow(clippy::too_many_arguments)]
fn login_card(
    pending: bool,
    error: Option<String>,
    on_add: impl FnMut(Event<PressEventData>) + 'static,
    mut offline_open: State<bool>,
    mut ely_open: State<bool>,
    mut offline_name: State<String>,
    mut ely_user: State<String>,
    mut ely_pass: State<String>,
    offline_running: bool,
    ely_running: bool,
    offline_error: Option<String>,
    ely_error: Option<String>,
    on_add_offline: impl FnMut(Event<PressEventData>) + 'static,
    on_add_ely: impl FnMut(Event<PressEventData>) + 'static,
) -> impl IntoElement {
    rect()
        .vertical()
        .spacing(12.)
        .cross_align(Alignment::Start)
        .child(
            Button::new()
                .primary()
                .large()
                .enabled(!pending)
                .on_press(on_add)
                .child(Icon::new(IconType::Globe01).size(16.))
                .text(if pending {
                    t("tglauncher.onboarding.account.signing_in")
                } else {
                    t("tglauncher.onboarding.account.add")
                }),
        )
        .maybe_child(error.map(|message| error_row(message)))
        .child({
            let mut offline_open_a = offline_open.clone();
            let mut ely_open_a = ely_open.clone();
            let mut offline_open_b = offline_open.clone();
            let mut ely_open_b = ely_open.clone();
            rect()
                .horizontal()
                .spacing(8.)
                .child(
                    Button::new()
                        .secondary()
                        .on_press(move |_| {
                            let open = !*offline_open_a.peek();
                            offline_open_a.set(open);
                            if open {
                                ely_open_a.set(false);
                            }
                        })
                        .child(Icon::new(IconType::Users01).size(14.))
                        .text(t("tglauncher.onboarding.account.add_offline")),
                )
                .child(
                    Button::new()
                        .secondary()
                        .on_press(move |_| {
                            let open = !*ely_open_b.peek();
                            ely_open_b.set(open);
                            if open {
                                offline_open_b.set(false);
                            }
                        })
                        .child(Icon::new(IconType::Key01).size(14.))
                        .text(t("tglauncher.onboarding.account.add_ely")),
                )
        })
        .maybe_child((*offline_open.read()).then(|| {
            rect()
                .vertical()
                .spacing(8.)
                .cross_align(Alignment::Start)
                .child(
                    TextInput::new(offline_name.clone())
                        .enabled(!offline_running)
                        .placeholder(t("tglauncher.onboarding.account.offline_username")),
                )
                .child(
                    Button::new()
                        .primary()
                        .enabled(!offline_running && !offline_name.read().trim().is_empty())
                        .on_press(on_add_offline)
                        .text(if offline_running {
                            t("tglauncher.onboarding.account.adding")
                        } else {
                            t("tglauncher.onboarding.account.add_offline")
                        }),
                )
                .maybe_child(offline_error.map(|message| error_row(message)))
                .into_element()
        }))
        .maybe_child((*ely_open.read()).then(|| {
            rect()
                .vertical()
                .spacing(8.)
                .cross_align(Alignment::Start)
                .child(
                    TextInput::new(ely_user.clone())
                        .enabled(!ely_running)
                        .placeholder(t("tglauncher.onboarding.account.ely_username")),
                )
                .child(
                    TextInput::new(ely_pass.clone())
                        .enabled(!ely_running)
                        .placeholder(t("tglauncher.onboarding.account.ely_password")),
                )
                .child(
                    Button::new()
                        .primary()
                        .enabled(
                            !ely_running
                                && !ely_user.read().trim().is_empty()
                                && !ely_pass.read().is_empty(),
                        )
                        .on_press(on_add_ely)
                        .text(if ely_running {
                            t("tglauncher.onboarding.account.signing_in")
                        } else {
                            t("tglauncher.onboarding.account.ely_sign_in")
                        }),
                )
                .maybe_child(ely_error.map(|message| error_row(message)))
                .into_element()
        }))
        .into_element()
}

fn error_row(message: String) -> Element {
    rect()
        .horizontal()
        .cross_align(Alignment::Center)
        .spacing(6.)
        .child(
            Icon::new(IconType::AlertTriangle)
                .size(13.)
                .color(colors::danger()),
        )
        .child(
            label()
                .text(message)
                .font_size(text_size(12.))
                .color(colors::danger()),
        )
        .into_element()
}

fn mutation_err_text<M>(mutation: &UseMutation<M>) -> Option<String>
where
    M: MutationCapability,
    M::Err: std::fmt::Display,
{
    match &*mutation.read().state() {
        MutationStateData::Settled { res: Err(err), .. } => Some(err.to_string()),
        MutationStateData::Loading {
            res: Some(Err(err)),
        } => Some(err.to_string()),
        _ => None,
    }
}
