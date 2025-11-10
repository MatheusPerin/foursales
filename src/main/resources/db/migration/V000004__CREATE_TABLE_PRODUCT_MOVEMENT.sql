create table if not exists `product_movement` (
    `id` bigint primary key auto_increment,
    `product_id` bigint not null,
    `quantity` integer not null,
    `type` varchar(10) not null,
    constraint `fk_product_movement_product` foreign key (`product_id`) references `product`(`id`)
);

create index `idx_product_movement_type_quantity` on `product_movement`(`type`, `quantity`);