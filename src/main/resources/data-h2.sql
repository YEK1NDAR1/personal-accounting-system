INSERT INTO users (id, username, password, nickname, token_version)
VALUES (1, 'zhangsan', '2a9e044be8998fe18c6d9396c5cb89241cbe8a03a7acc2a23b82c439a3b39757', '张三', 0);

INSERT INTO category (id, user_id, name, type, icon, color, sort_order, system_default, enabled)
VALUES
    (1, 1, '工资', 'income', 'wallet', '#146c63', 1, TRUE, TRUE),
    (2, 1, '餐饮', 'expense', 'utensils', '#b45309', 1, TRUE, TRUE),
    (3, 1, '交通', 'expense', 'car', '#2563eb', 2, TRUE, TRUE),
    (4, 1, '学习', 'expense', 'book', '#7c3aed', 3, TRUE, TRUE);
