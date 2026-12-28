use actix_web::{App, HttpServer, middleware::DefaultHeaders, web};
use sqlx::postgres::PgPoolOptions;
use std::{env, time::Duration};

#[actix_web::main]
async fn main() -> Result<(), Box<dyn std::error::Error>> {
    let pool = PgPoolOptions::new()
        .max_connections(5)
        .acquire_timeout(Duration::from_secs(5))
        .connect(&env::var("DATABASE_URL")?)
        .await?;
    sqlx::migrate!().run(&pool).await?;
    let address = env::var("AXIOM_BIND").unwrap_or_else(|_| "127.0.0.1:8080".into());
    let data = web::Data::new(pool);
    HttpServer::new(move || {
        App::new()
            .app_data(data.clone())
            .wrap(DefaultHeaders::new().add(("Cache-Control", "no-store")))
            .configure(axiom_server::api)
    })
    .workers(2)
    .bind(address)?
    .run()
    .await?;
    Ok(())
}
