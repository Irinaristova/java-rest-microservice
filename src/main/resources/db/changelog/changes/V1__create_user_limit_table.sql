CREATE TABLE IF NOT EXISTS user_limit (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    current_limit DECIMAL(19, 2) NOT NULL,
    reserved_amount DECIMAL(19, 2) NOT NULL DEFAULT 0.00,
    available_limit DECIMAL(19, 2) GENERATED ALWAYS AS (current_limit - reserved_amount) STORED,
    last_reset_date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_user_limit_user_id ON user_limit(user_id);
CREATE INDEX IF NOT EXISTS idx_user_limit_last_reset_date ON user_limit(last_reset_date);

CREATE TABLE IF NOT EXISTS limit_operation (
    id BIGSERIAL PRIMARY KEY,
    operation_id VARCHAR(255) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    amount DECIMAL(19, 2) NOT NULL,
    status VARCHAR(50) NOT NULL,
    reserved_at TIMESTAMP,
    confirmed_at TIMESTAMP,
    cancelled_at TIMESTAMP,
    restored_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_limit_operation_user_id ON limit_operation(user_id);
CREATE INDEX IF NOT EXISTS idx_limit_operation_operation_id ON limit_operation(operation_id);
CREATE INDEX IF NOT EXISTS idx_limit_operation_status ON limit_operation(status);

COMMENT ON TABLE user_limit IS 'Таблица лимитов пользователей';
COMMENT ON COLUMN user_limit.user_id IS 'Идентификатор пользователя';
COMMENT ON COLUMN user_limit.current_limit IS 'Текущий лимит';
COMMENT ON COLUMN user_limit.reserved_amount IS 'Зарезервированная сумма';
COMMENT ON COLUMN user_limit.available_limit IS 'Доступный лимит (current_limit - reserved_amount)';
COMMENT ON COLUMN user_limit.last_reset_date IS 'Дата последнего сброса лимита';

COMMENT ON TABLE limit_operation IS 'Таблица операций с лимитами';
COMMENT ON COLUMN limit_operation.operation_id IS 'Уникальный идентификатор операции во внешней системе';
COMMENT ON COLUMN limit_operation.user_id IS 'Идентификатор пользователя';
COMMENT ON COLUMN limit_operation.amount IS 'Сумма операции';
COMMENT ON COLUMN limit_operation.status IS 'Статус операции: RESERVED, CONFIRMED, CANCELLED, RESTORED';