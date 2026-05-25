# EmailService

Copy application-example.yml to application.yml and fill in your email password.

- Email: fill in your email password
- RabbitMQ: using localhost by default, make sure RabbitMQ is running locally
- MongoDB: already configured with Atlas, no changes needed

Will migrate to Spring Cloud Config later.

## Usage
Send a JSON message to RabbitMQ queue:
{"to": "email@example.com", "subject": "subject", "body": "content"}