-- Seata AT模式undo_log表
-- 用于各业务数据库

CREATE TABLE IF NOT EXISTS `undo_log`
(
    `branch_id`     BIGINT       NOT NULL COMMENT '分支事务ID',
    `xid`           VARCHAR(128) NOT NULL COMMENT '全局事务ID',
    `context`       VARCHAR(128) NOT NULL COMMENT '上下文',
    `rollback_info` LONGBLOB     NOT NULL COMMENT '回滚信息',
    `log_status`    INT(11)      NOT NULL COMMENT '状态：0-正常，1-已回滚',
    `log_created`   DATETIME     NOT NULL COMMENT '创建时间',
    `log_modified`  DATETIME     NOT NULL COMMENT '修改时间',
    UNIQUE KEY `ux_undo_log` (`xid`, `branch_id`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 1
  DEFAULT CHARSET = utf8mb4 COMMENT ='AT模式undo_log表';

-- 在music_user数据库中执行
USE music_user;
-- CREATE TABLE IF NOT EXISTS `undo_log` (...上面的SQL...);

-- 在music_song数据库中执行
USE music_song;
-- CREATE TABLE IF NOT EXISTS `undo_log` (...上面的SQL...);

-- 在music_search数据库中执行
USE music_search;
-- CREATE TABLE IF NOT EXISTS `undo_log` (...上面的SQL...);
