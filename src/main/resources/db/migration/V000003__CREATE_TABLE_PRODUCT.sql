create table if not exists `product` (
    `id` bigint primary key auto_increment,
    `name` varchar(255) not null,
    `description` varchar(255) not null,
    `category` varchar(50) not null,
    `price` decimal(10, 2) not null,
    `created_at` datetime not null,
    `updated_at` datetime
);