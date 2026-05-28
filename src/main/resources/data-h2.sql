INSERT INTO users (id, username, password, nickname)
VALUES (1, 'zhangsan', '2a9e044be8998fe18c6d9396c5cb89241cbe8a03a7acc2a23b82c439a3b39757', '张三');

INSERT INTO category (id, user_id, name, type)
VALUES
    (1, 1, '工资', 'income'),
    (2, 1, '餐饮', 'expense'),
    (3, 1, '交通', 'expense'),
    (4, 1, '学习', 'expense');
