fn main() {
    // SQLx embeds migration files at compile time. Rebuild for new files too.
    println!("cargo:rerun-if-changed=migrations");
}
