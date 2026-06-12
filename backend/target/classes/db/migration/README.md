# Database migrations

Flyway runs these files in version order when the Spring Boot application starts.

- `V1__create_pos_schema.sql` creates the menu, order, order-item, payment, and receipt tables. It also adds constraints, indexes, foreign-key deletion behavior, and the menu-item `updated_at` trigger.
- `V2__seed_menu_items.sql` inserts the five sample menu items required for the MVP.

Money is always stored as integer cents. For example, RM 8.90 is stored as `890`.

Do not edit an applied migration in a shared or production database. Add a new versioned migration instead.
