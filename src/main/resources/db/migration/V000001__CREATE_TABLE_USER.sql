create table if not exists `user` (
    `id` bigint primary key auto_increment,
    `name` varchar(255) not null,
    `username` varchar(255) not null unique,
    `email` varchar(255) not null unique,
    `password` varchar(255) not null,
    `role` varchar(20) not null,
    `token` varchar(255)
);