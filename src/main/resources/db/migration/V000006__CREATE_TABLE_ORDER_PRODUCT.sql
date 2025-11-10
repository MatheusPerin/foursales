create table if not exists `order_product` (
    `id` bigint primary key auto_increment,
    `order_id` bigint not null,
    `product_id` bigint not null,
    `quantity` int not null,
    `price` decimal(19,2) not null,
    constraint `fk_order_product_order` foreign key (`order_id`) references `order` (`id`),
    constraint `fk_order_product_product` foreign key (`product_id`) references `product` (`id`)
);

create index `idx_order_product_order_id` on `order_product` (`order_id`);
create index `idx_order_product_product_id` on `order_product` (`product_id`);