# Middleman

## Kullanılan teknolojiler

| Alan | Teknoloji |
|---|---|
| Dil / Çalışma zamanı | Java 21 |
| Framework | Spring Boot 4.2.1 (Spring MVC) |
| Derleme | Gradle (wrapper) |
| Veritabanı | Oracle Database Free (`FREEPDB1`) |
| Veri erişimi | Spring Data JPA / Hibernate |
| Şema yönetimi | Flyway (Oracle) |
| Güvenlik | Spring Security + OAuth2 Resource Server (Nimbus JWT) |
| API dokümanı | springdoc-openapi (Swagger UI) |
| Doğrulama | Jakarta Bean Validation |
| Yardımcı | Lombok |
| Gözlemlenebilirlik | Actuator, Micrometer (Prometheus, Brave tracing) |
| Log toplama (isteğe bağlı) | Filebeat, Elasticsearch, Kibana |
| Test | JUnit, Spring Boot Test, H2 (bellek içi) |


Ortam değişkenleri:

| Değişken | Açıklama |
|---|---|
| `DB_USERNAME` | Veritabanı kullanıcısı (`middleman`) |
| `DB_PASSWORD` | Veritabanı parolası |
| `JWT_SECRET` | JWT imza sırrı, en az 32 bayt |
| `DB_URL` | İsteğe bağlı, varsayılan `jdbc:oracle:thin:@//localhost:1521/FREEPDB1` |




## Testler

```bat
gradlew test
```
