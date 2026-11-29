fn main() {
    #[cfg(windows)]
    {
        let mut res = winresource::WindowsResource::new();
        res.set_icon("icons/icon.ico");

        let version = env!("CARGO_PKG_VERSION");
        res.set("CompanyName", "TG");
        res.set("ProductName", "TG Launcher");
        res.set("FileDescription", "TG Launcher");
        res.set("LegalCopyright", "© 2026 TG");
        res.set("OriginalFilename", "tglauncher_app.exe");
        res.set("InternalName", "tglauncher_app");
        res.set("FileVersion", version);
        res.set("ProductVersion", version);

        res.compile()
            .expect("failed to embed Windows icon resource");
    }
}
