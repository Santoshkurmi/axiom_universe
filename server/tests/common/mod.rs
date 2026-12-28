use actix_web::{App, http::Method, test, web};
use serde_json::Value;
use sqlx::PgPool;

pub async fn request(
    pool: &PgPool,
    token: &str,
    method: Method,
    path: &str,
    body: Value,
) -> (u16, Value) {
    let app = test::init_service(
        App::new()
            .app_data(web::Data::new(pool.clone()))
            .configure(axiom_server::api),
    )
    .await;
    let req = test::TestRequest::default()
        .method(method)
        .uri(path)
        .insert_header(("Authorization", format!("Bearer {token}")))
        .set_json(body)
        .to_request();
    let reply = test::call_service(&app, req).await;
    (reply.status().as_u16(), test::read_body_json(reply).await)
}
pub async fn guest(pool: &PgPool) -> String {
    let (status, body) = request(pool, "", Method::POST, "/v1/guests", Value::Null).await;
    assert_eq!(status, 200);
    body["token"].as_str().unwrap().to_string()
}
