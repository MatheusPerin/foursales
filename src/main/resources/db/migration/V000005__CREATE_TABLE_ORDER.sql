create table if not exists `order` (
    `id` bigint primary key auto_increment,
    `user_id` bigint not null,
    `description` varchar(255),
    `type` varchar(20) not null,
    `status` varchar(20) not null,
    `finished_date` date,
    `created_at` datetime not null,
    `updated_at` datetime,
    constraint `fk_order_user` foreign key (`user_id`) references `user` (`id`)
);

create index `idx_order_user_id` on `order` (`user_id`);
create index `idx_order_finished_date` on `order` (`finished_date`);