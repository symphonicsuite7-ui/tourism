create table carousel
(
    id        int auto_increment comment '轮播图ID，主键，自增'
        primary key,
    img_url   varchar(255)         not null comment '图片URL',
    caption   varchar(100)         null comment '图片说明',
    link_url  varchar(255)         null comment '点击图片跳转的链接',
    is_active tinyint(1) default 1 null comment '是否激活，默认激活',
    title     varchar(50)          null comment '轮播图标题'
)
    comment '轮播图表';

create table forum_article
(
    id           bigint auto_increment comment '主键'
        primary key,
    user_id      bigint                       not null comment '用户名',
    title        varchar(100) charset utf8mb4 not null comment '文章标题',
    rich_content longtext charset utf8mb4     not null comment '富文本内容',
    like_count   int       default 0          not null comment '点赞数',
    create_time  datetime                     not null comment '创建时间',
    is_top       binary(1) default 0x30       not null comment '是否置顶',
    category     int                          not null comment '类别'
)
    collate = utf8mb4_unicode_ci;

create table user
(
    id                 bigint auto_increment comment '用户ID'
        primary key,
    username           varchar(50)                                                not null comment '用户名',
    password           varchar(255)                                               not null comment '密码(加密存储)',
    email              varchar(100)                                               not null comment '邮箱',
    first_name         varchar(50)                                                not null comment '名',
    last_name          varchar(50)                                                not null comment '姓',
    nationality        varchar(50)                                                null comment '国籍',
    preferred_language varchar(10)                      default 'en'              not null comment '偏好语言(en/ja/ko/zh等)',
    phone              varchar(20)                                                null comment '联系电话',
    gender             enum ('male', 'female', 'other') default 'other'           not null comment '性别',
    birth_date         date                                                       null comment '出生日期',
    avatar_url         varchar(255)                                               null comment '头像URL',
    registration_date  datetime                         default CURRENT_TIMESTAMP not null comment '注册时间',
    last_login         datetime                                                   null comment '最后登录时间',
    user_status        tinyint                          default 1                 not null comment '用户状态：0-管理员，1-正常用户，2-禁用用户',
    constraint username
        unique (username)
)
    comment '游客用户表' collate = utf8mb4_unicode_ci;

create table forum_comment
(
    id          bigint auto_increment
        primary key,
    article_id  bigint       not null,
    user_id     bigint       not null,
    content     varchar(255) not null,
    create_time datetime     not null,
    constraint fk_comment_article
        foreign key (article_id) references forum_article (id)
            on delete cascade,
    constraint fk_comment_user
        foreign key (user_id) references user (id)
            on delete cascade
);

create index fk_comment_article_idx
    on forum_comment (article_id);

create index fk_comment_user_idx
    on forum_comment (user_id);

create table remind
(
    id      int auto_increment comment '主键'
        primary key,
    user_id bigint null comment '用户关联表',
    content text   null,
    time    date   null,
    constraint remind_user_id_fk
        foreign key (user_id) references user (id)
);

create table travel_plan
(
    id          bigint auto_increment
        primary key,
    username    varchar(50) collate utf8mb4_unicode_ci not null comment '用户名',
    title       varchar(255)                           not null,
    plan        text                                   null,
    create_time date                                   not null,
    start_time  date                                   null comment '行程开始时间',
    end_time    date                                   null comment '旅程结束时间',
    constraint username
        foreign key (username) references user (username)
);



create index username_idx
    on travel_plan (username);

create index idx_email
    on user (email);

create index idx_nationality
    on user (nationality);

CREATE TABLE city_info (
                           id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
                           city_name VARCHAR(255) COMMENT '城市名称',
                           notice TEXT COMMENT '注意事项',
                           custom TEXT COMMENT '风俗习惯',
                           overview TEXT COMMENT '城市概览'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='城市信息表';
