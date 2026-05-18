/*
 Navicat Premium Data Transfer

 Source Server         : 1
 Source Server Type    : MySQL
 Source Server Version : 80012
 Source Host           : localhost:3306
 Source Schema         : smart_library

 Target Server Type    : MySQL
 Target Server Version : 80012
 File Encoding         : 65001

 Date: 18/05/2026 20:28:33
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for lib_activity
-- ----------------------------
DROP TABLE IF EXISTS `lib_activity`;
CREATE TABLE `lib_activity`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `activity_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `start_time` datetime NOT NULL,
  `end_time` datetime NULL DEFAULT NULL,
  `location` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `quota` int(11) NULL DEFAULT 0,
  `signup_count` int(11) NULL DEFAULT 0,
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'UPCOMING' COMMENT 'UPCOMING/ONGOING/COMPLETED',
  `cover_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of lib_activity
-- ----------------------------
INSERT INTO `lib_activity` VALUES (2056340942836166658, '冒烟测试活动', '用于全模块测试的临时活动', 'LECTURE', '2026-05-20 10:00:00', '2026-05-20 11:00:00', '测试报告厅', 20, 0, 'DRAFT', NULL, '2026-05-18 19:47:40', '2026-05-18 19:47:40');
INSERT INTO `lib_activity` VALUES (2056346890480832513, '回归测试活动', 'known issues smoke', 'LECTURE', '2026-05-20 10:00:00', '2026-05-20 11:00:00', '报告厅', 10, 0, 'DRAFT', NULL, '2026-05-18 20:11:18', '2026-05-18 20:11:18');
INSERT INTO `lib_activity` VALUES (2056349465225707521, '回归测试活动', 'known issues smoke', 'LECTURE', '2026-05-20 10:00:00', '2026-05-20 11:00:00', '报告厅', 10, 0, 'DRAFT', NULL, '2026-05-18 20:21:32', '2026-05-18 20:21:32');

-- ----------------------------
-- Table structure for lib_activity_signup
-- ----------------------------
DROP TABLE IF EXISTS `lib_activity_signup`;
CREATE TABLE `lib_activity_signup`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `activity_id` bigint(20) NOT NULL,
  `signup_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `check_in` tinyint(4) NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_activity`(`user_id` ASC, `activity_id` ASC) USING BTREE,
  INDEX `activity_id`(`activity_id` ASC) USING BTREE,
  CONSTRAINT `lib_activity_signup_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `lib_activity_signup_ibfk_2` FOREIGN KEY (`activity_id`) REFERENCES `lib_activity` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of lib_activity_signup
-- ----------------------------

-- ----------------------------
-- Table structure for lib_book
-- ----------------------------
DROP TABLE IF EXISTS `lib_book`;
CREATE TABLE `lib_book`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `isbn` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `author` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `publisher` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `publish_year` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `clc_category` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '中图分类',
  `tags` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `cover_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `total_qty` int(11) NULL DEFAULT 0,
  `available_qty` int(11) NULL DEFAULT 0,
  `borrower_count` int(11) NULL DEFAULT 0,
  `rating` double NULL DEFAULT 0,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_isbn`(`isbn` ASC) USING BTREE,
  INDEX `idx_clc`(`clc_category` ASC) USING BTREE,
  INDEX `idx_title`(`title` ASC) USING BTREE,
  FULLTEXT INDEX `ft_title_author`(`title`, `author`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of lib_book
-- ----------------------------
INSERT INTO `lib_book` VALUES (100001, '9787020002207', '红楼梦', '曹雪芹', '人民文学出版社', '2008', 'I242.4', '古典文学,四大名著', '《红楼梦》是一部具有世界影响力的人情小说作品。', 'https://picsum.photos/200/300?random=100001', 5, 5, 37, 4.817501858182065, '2026-01-29 19:46:41', '2026-01-29 19:46:41');
INSERT INTO `lib_book` VALUES (100002, '9787020002214', '三国演义', '罗贯中', '人民文学出版社', '2010', 'I242.4', '古典文学,四大名著', '《三国演义》是中国第一部长篇章回体历史演义小说。', 'https://picsum.photos/200/300?random=100002', 3, 3, 43, 4.3768248185194025, '2026-04-28 19:46:41', '2026-04-28 19:46:41');
INSERT INTO `lib_book` VALUES (100003, '9787020002221', '水浒传', '施耐庵', '人民文学出版社', '2009', 'I242.4', '古典文学,四大名著', '《水浒传》是中国历史上第一部用白话文写成的长篇小说。', 'https://picsum.photos/200/300?random=100003', 4, 4, 13, 4.739190982257607, '2025-12-15 19:46:41', '2025-12-15 19:46:41');
INSERT INTO `lib_book` VALUES (100004, '9787020002238', '西游记', '吴承恩', '人民文学出版社', '2011', 'I242.4', '古典文学,四大名著', '《西游记》是中国古代第一部浪漫主义章回体长篇神魔小说。', 'https://picsum.photos/200/300?random=100004', 5, 5, 40, 4.4498258904160055, '2026-04-28 19:46:41', '2026-04-28 19:46:41');
INSERT INTO `lib_book` VALUES (100005, '9787561345979', '百年孤独', '马尔克斯', '南海出版公司', '2017', 'I775.45', '魔幻现实主义,拉美文学', '《百年孤独》是魔幻现实主义文学的代表作。', 'https://picsum.photos/200/300?random=100005', 3, 3, 18, 4.103021292809847, '2026-02-13 19:46:41', '2026-02-13 19:46:41');
INSERT INTO `lib_book` VALUES (100006, '9787020103944', '平凡的世界', '路遥', '人民文学出版社', '2005', 'I247.57', '当代文学,茅盾文学奖', '《平凡的世界》是一部现实主义小说。', 'https://picsum.photos/200/300?random=100006', 4, 4, 11, 4.517105947275885, '2025-10-30 19:46:41', '2025-10-30 19:46:41');
INSERT INTO `lib_book` VALUES (100007, '9787544734653', '活着', '余华', '作家出版社', '2012', 'I247.57', '当代文学,伤痕文学', '《活着》是余华的代表作。', 'https://picsum.photos/200/300?random=100007', 5, 5, 33, 4.28035379318898, '2025-11-12 19:46:41', '2025-11-12 19:46:41');
INSERT INTO `lib_book` VALUES (100008, '9787532742998', '围城', '钱钟书', '人民文学出版社', '1991', 'I246.5', '现代文学,讽刺小说', '《围城》被誉为\"新儒林外史\"。', 'https://picsum.photos/200/300?random=100008', 3, 3, 6, 4.356748518177028, '2025-09-15 19:46:41', '2025-09-15 19:46:41');
INSERT INTO `lib_book` VALUES (100009, '9787544265995', '解忧杂货店', '东野圭吾', '南海出版公司', '2014', 'I313.45', '日本文学,治愈系', '《解忧杂货店》是长篇奇幻温情小说。', 'https://picsum.photos/200/300?random=100009', 5, 5, 8, 4.547652857846938, '2025-08-09 19:46:41', '2025-08-09 19:46:41');
INSERT INTO `lib_book` VALUES (100010, '9787513312682', '嫌疑人X的献身', '东野圭吾', '南海出版公司', '2014', 'I313.45', '日本文学,推理小说', '《嫌疑人X的献身》是长篇推理小说。', 'https://picsum.photos/200/300?random=100010', 3, 3, 49, 4.815684057519064, '2025-09-30 19:46:41', '2025-09-30 19:46:41');
INSERT INTO `lib_book` VALUES (100011, '9787530210534', '追风筝的人', '胡赛尼', '上海人民出版社', '2006', 'I712.45', '美国文学,阿富汗', '《追风筝的人》是美籍阿富汗作家的第一部长篇小说。', 'https://picsum.photos/200/300?random=100011', 3, 3, 26, 4.790476518284711, '2026-01-26 19:46:41', '2026-01-26 19:46:41');
INSERT INTO `lib_book` VALUES (100012, '9787540249324', '小王子', '圣埃克苏佩里', '人民文学出版社', '2018', 'I565.88', '法国文学,童话', '《小王子》是著名儿童文学短篇小说。', 'https://picsum.photos/200/300?random=100012', 3, 3, 26, 4.592516400218195, '2026-02-03 19:46:41', '2026-02-03 19:46:41');
INSERT INTO `lib_book` VALUES (100013, '9787544727208', '1984', '奥威尔', '译林出版社', '2011', 'I561.45', '英国文学,反乌托邦', '《1984》是反乌托邦小说。', 'https://picsum.photos/200/300?random=100013', 5, 5, 13, 4.430861493610563, '2025-06-08 19:46:41', '2025-06-08 19:46:41');
INSERT INTO `lib_book` VALUES (100014, '9787540217785', '傲慢与偏见', '奥斯汀', '人民文学出版社', '2003', 'I561.44', '英国文学,爱情小说', '《傲慢与偏见》是奥斯汀的代表作。', 'https://picsum.photos/200/300?random=100014', 3, 3, 21, 4.453314147996317, '2025-10-15 19:46:41', '2025-10-15 19:46:41');
INSERT INTO `lib_book` VALUES (100015, '9787544762778', '三体', '刘慈欣', '重庆出版社', '2008', 'I247.55', '科幻小说,雨果奖', '《三体》是长篇科幻小说。', 'https://picsum.photos/200/300?random=100015', 3, 3, 26, 4.753493550737894, '2026-04-09 19:46:41', '2026-04-09 19:46:41');
INSERT INTO `lib_book` VALUES (100016, '9787506365437', '蛙', '莫言', '作家出版社', '2012', 'I247.57', '当代文学,诺贝尔文学奖', '《蛙》是莫言创作的长篇小说。', 'https://picsum.photos/200/300?random=100016', 3, 3, 10, 4.568257700874452, '2026-04-12 19:46:41', '2026-04-12 19:46:41');
INSERT INTO `lib_book` VALUES (100017, '9787020014558', '子夜', '茅盾', '人民文学出版社', '2000', 'I246.5', '现代文学,左翼文学', '《子夜》是茅盾创作的一部长篇小说。', 'https://picsum.photos/200/300?random=100017', 3, 3, 7, 4.031054144702561, '2025-12-05 19:46:41', '2025-12-05 19:46:41');
INSERT INTO `lib_book` VALUES (100018, '9787020024759', '家', '巴金', '人民文学出版社', '2000', 'I246.5', '现代文学,激流三部曲', '《家》是巴金的长篇小说。', 'https://picsum.photos/200/300?random=100018', 5, 5, 37, 4.282032879321105, '2026-04-21 19:46:41', '2026-04-21 19:46:41');
INSERT INTO `lib_book` VALUES (100019, '9787544733083', '霍乱时期的爱情', '马尔克斯', '南海出版公司', '2015', 'I775.45', '拉美文学,爱情小说', '《霍乱时期的爱情》是马尔克斯的代表作。', 'https://picsum.photos/200/300?random=100019', 4, 4, 20, 4.774133340747975, '2025-10-02 19:46:41', '2025-10-02 19:46:41');
INSERT INTO `lib_book` VALUES (100020, '9787532748006', '挪威的森林', '村上春树', '上海译文出版社', '2018', 'I313.45', '日本文学,都市小说', '《挪威的森林》是长篇爱情小说。', 'https://picsum.photos/200/300?random=100020', 3, 3, 8, 4.855861240963126, '2025-06-03 19:46:41', '2025-06-03 19:46:41');
INSERT INTO `lib_book` VALUES (100021, '9787544291170', '白夜行', '东野圭吾', '南海出版公司', '2017', 'I313.45', '日本文学,推理小说', '《白夜行》是东野圭吾的代表作。', 'https://picsum.photos/200/300?random=100021', 3, 3, 11, 4.056100404516732, '2026-03-17 19:46:41', '2026-03-17 19:46:41');
INSERT INTO `lib_book` VALUES (100022, '9787020146424', '额尔古纳河右岸', '迟子建', '人民文学出版社', '2019', 'I247.57', '当代文学,茅盾文学奖', '迟子建所著的长篇小说。', 'https://picsum.photos/200/300?random=100022', 5, 5, 48, 4.244058137892532, '2026-03-23 19:46:41', '2026-03-23 19:46:41');
INSERT INTO `lib_book` VALUES (100023, '9787506377752', '红高粱家族', '莫言', '作家出版社', '2012', 'I247.57', '当代文学,诺贝尔文学奖', '《红高粱家族》是莫言的作品。', 'https://picsum.photos/200/300?random=100023', 5, 5, 49, 4.688321934592173, '2025-10-24 19:46:41', '2025-10-24 19:46:41');
INSERT INTO `lib_book` VALUES (100024, '9787101004625', '唐诗三百首', '蘅塘退士', '中华书局', '2013', 'I222.742', '唐代,诗词选集', '《唐诗三百首》是流传很广的唐诗选集。', 'https://picsum.photos/200/300?random=100024', 4, 4, 27, 4.693008933636418, '2025-11-28 19:46:41', '2025-11-28 19:46:41');
INSERT INTO `lib_book` VALUES (100025, '9787560013459', '老人与海', '海明威', '外语教学与研究出版社', '2000', 'I712.45', '美国文学,中篇小说', '《老人与海》是海明威最具代表性的作品之一。', 'https://picsum.photos/200/300?random=100025', 3, 3, 10, 4.246118796323698, '2025-07-08 19:46:41', '2025-07-08 19:46:41');
INSERT INTO `lib_book` VALUES (100026, '9787540440213', '基督山伯爵', '大仲马', '湖南文艺出版社', '2011', 'I565.44', '法国文学,冒险小说', '《基督山伯爵》是法国作家大仲马的杰出作品。', 'https://picsum.photos/200/300?random=100026', 3, 3, 36, 4.675454110663863, '2025-10-06 19:46:41', '2025-10-06 19:46:41');
INSERT INTO `lib_book` VALUES (100027, '9787544734257', '简·爱', '夏洛蒂·勃朗特', '译林出版社', '2015', 'I561.44', '英国文学,女性文学', '《简·爱》是夏洛蒂·勃朗特创作的长篇小说。', 'https://picsum.photos/200/300?random=100027', 5, 5, 37, 4.670852006105671, '2025-10-31 19:46:41', '2025-10-31 19:46:41');
INSERT INTO `lib_book` VALUES (100028, '9787532739954', '悲惨世界', '雨果', '上海译文出版社', '2010', 'I565.44', '法国文学,世界名著', '《悲惨世界》是维克多·雨果发表的一部长篇小说。', 'https://picsum.photos/200/300?random=100028', 3, 3, 39, 4.497973734435611, '2025-10-10 19:46:41', '2025-10-10 19:46:41');
INSERT INTO `lib_book` VALUES (100029, '9787020103374', '巴黎圣母院', '雨果', '人民文学出版社', '2015', 'I565.44', '法国文学,浪漫主义', '《巴黎圣母院》是文学家维克多·雨果所著。', 'https://picsum.photos/200/300?random=100029', 4, 4, 10, 4.398528590350421, '2025-12-06 19:46:41', '2025-12-06 19:46:41');
INSERT INTO `lib_book` VALUES (100030, '9787532740070', '红与黑', '司汤达', '上海译文出版社', '2010', 'I565.44', '法国文学,批判现实主义', '《红与黑》是司汤达创作的长篇小说。', 'https://picsum.photos/200/300?random=100030', 3, 3, 3, 4.744562132275369, '2025-05-21 19:46:41', '2025-05-21 19:46:41');

-- ----------------------------
-- Table structure for lib_book_instance
-- ----------------------------
DROP TABLE IF EXISTS `lib_book_instance`;
CREATE TABLE `lib_book_instance`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `book_id` bigint(20) NOT NULL,
  `barcode` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `rfid` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'AVAILABLE' COMMENT 'AVAILABLE/BORROWED/LOST/DAMAGED',
  `location_floor` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `location_area` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `location_shelf` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `barcode`(`barcode` ASC) USING BTREE,
  INDEX `book_id`(`book_id` ASC) USING BTREE,
  INDEX `idx_barcode`(`barcode` ASC) USING BTREE,
  INDEX `idx_rfid`(`rfid` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  CONSTRAINT `lib_book_instance_ibfk_1` FOREIGN KEY (`book_id`) REFERENCES `lib_book` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of lib_book_instance
-- ----------------------------
INSERT INTO `lib_book_instance` VALUES (200001, 100001, 'TESTBC-100001-00', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-10-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200002, 100001, 'TESTBC-100001-01', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-08-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200003, 100002, 'TESTBC-100002-00', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-11-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200004, 100002, 'TESTBC-100002-01', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-07-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200005, 100003, 'TESTBC-100003-00', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-07-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200006, 100003, 'TESTBC-100003-01', NULL, 'AVAILABLE', NULL, NULL, NULL, '2026-02-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200007, 100004, 'TESTBC-100004-00', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-06-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200008, 100004, 'TESTBC-100004-01', NULL, 'AVAILABLE', NULL, NULL, NULL, '2026-02-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200009, 100005, 'TESTBC-100005-00', NULL, 'AVAILABLE', NULL, NULL, NULL, '2026-01-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200010, 100005, 'TESTBC-100005-01', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-10-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200011, 100006, 'TESTBC-100006-00', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-09-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200012, 100006, 'TESTBC-100006-01', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-12-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200013, 100007, 'TESTBC-100007-00', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-06-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200014, 100007, 'TESTBC-100007-01', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-06-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200015, 100008, 'TESTBC-100008-00', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-07-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200016, 100008, 'TESTBC-100008-01', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-08-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200017, 100009, 'TESTBC-100009-00', NULL, 'AVAILABLE', NULL, NULL, NULL, '2026-05-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200018, 100009, 'TESTBC-100009-01', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-10-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200019, 100010, 'TESTBC-100010-00', NULL, 'AVAILABLE', NULL, NULL, NULL, '2026-05-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200020, 100010, 'TESTBC-100010-01', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-08-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200021, 100011, 'TESTBC-100011-00', NULL, 'AVAILABLE', NULL, NULL, NULL, '2026-01-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200022, 100011, 'TESTBC-100011-01', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-08-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200023, 100012, 'TESTBC-100012-00', NULL, 'AVAILABLE', NULL, NULL, NULL, '2026-04-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200024, 100012, 'TESTBC-100012-01', NULL, 'AVAILABLE', NULL, NULL, NULL, '2026-02-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200025, 100013, 'TESTBC-100013-00', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-12-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200026, 100013, 'TESTBC-100013-01', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-07-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200027, 100014, 'TESTBC-100014-00', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-09-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200028, 100014, 'TESTBC-100014-01', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-07-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200029, 100015, 'TESTBC-100015-00', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-10-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200030, 100015, 'TESTBC-100015-01', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-07-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200031, 100016, 'TESTBC-100016-00', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-07-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200032, 100016, 'TESTBC-100016-01', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-11-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200033, 100017, 'TESTBC-100017-00', NULL, 'AVAILABLE', NULL, NULL, NULL, '2026-01-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200034, 100017, 'TESTBC-100017-01', NULL, 'AVAILABLE', NULL, NULL, NULL, '2026-05-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200035, 100018, 'TESTBC-100018-00', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-06-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200036, 100018, 'TESTBC-100018-01', NULL, 'AVAILABLE', NULL, NULL, NULL, '2026-04-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200037, 100019, 'TESTBC-100019-00', NULL, 'AVAILABLE', NULL, NULL, NULL, '2026-05-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200038, 100019, 'TESTBC-100019-01', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-11-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200039, 100020, 'TESTBC-100020-00', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-11-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200040, 100020, 'TESTBC-100020-01', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-10-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200041, 100021, 'TESTBC-100021-00', NULL, 'AVAILABLE', NULL, NULL, NULL, '2026-02-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200042, 100021, 'TESTBC-100021-01', NULL, 'AVAILABLE', NULL, NULL, NULL, '2026-05-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200043, 100022, 'TESTBC-100022-00', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-09-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200044, 100022, 'TESTBC-100022-01', NULL, 'AVAILABLE', NULL, NULL, NULL, '2026-01-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200045, 100023, 'TESTBC-100023-00', NULL, 'AVAILABLE', NULL, NULL, NULL, '2026-05-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200046, 100023, 'TESTBC-100023-01', NULL, 'AVAILABLE', NULL, NULL, NULL, '2026-03-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200047, 100024, 'TESTBC-100024-00', NULL, 'AVAILABLE', NULL, NULL, NULL, '2026-01-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200048, 100024, 'TESTBC-100024-01', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-08-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200049, 100025, 'TESTBC-100025-00', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-12-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200050, 100025, 'TESTBC-100025-01', NULL, 'AVAILABLE', NULL, NULL, NULL, '2026-01-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200051, 100026, 'TESTBC-100026-00', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-12-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200052, 100026, 'TESTBC-100026-01', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-06-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200053, 100027, 'TESTBC-100027-00', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-08-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200054, 100027, 'TESTBC-100027-01', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-08-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200055, 100028, 'TESTBC-100028-00', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-10-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200056, 100028, 'TESTBC-100028-01', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-11-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200057, 100029, 'TESTBC-100029-00', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-11-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200058, 100029, 'TESTBC-100029-01', NULL, 'AVAILABLE', NULL, NULL, NULL, '2025-10-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200059, 100030, 'TESTBC-100030-00', NULL, 'AVAILABLE', NULL, NULL, NULL, '2026-02-18 19:46:41');
INSERT INTO `lib_book_instance` VALUES (200060, 100030, 'TESTBC-100030-01', NULL, 'AVAILABLE', NULL, NULL, NULL, '2026-05-18 19:46:41');

-- ----------------------------
-- Table structure for lib_booklist
-- ----------------------------
DROP TABLE IF EXISTS `lib_booklist`;
CREATE TABLE `lib_booklist`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `book_ids` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '逗号分隔的图书ID',
  `is_public` tinyint(4) NULL DEFAULT 1,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  CONSTRAINT `lib_booklist_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of lib_booklist
-- ----------------------------
INSERT INTO `lib_booklist` VALUES (2056346976162074625, 2056339536813191169, '??????', NULL, '100001', 1, '2026-05-18 20:11:39');

-- ----------------------------
-- Table structure for lib_borrow_record
-- ----------------------------
DROP TABLE IF EXISTS `lib_borrow_record`;
CREATE TABLE `lib_borrow_record`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `instance_id` bigint(20) NOT NULL,
  `book_id` bigint(20) NOT NULL,
  `borrow_time` datetime NOT NULL,
  `due_time` datetime NOT NULL,
  `return_time` datetime NULL DEFAULT NULL,
  `renew_count` int(11) NULL DEFAULT 0,
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'BORROWING' COMMENT 'BORROWING/RETURNED/OVERDUE',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_instance_time`(`user_id` ASC, `instance_id` ASC, `borrow_time` ASC) USING BTREE,
  INDEX `instance_id`(`instance_id` ASC) USING BTREE,
  INDEX `book_id`(`book_id` ASC) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_due`(`due_time` ASC) USING BTREE,
  CONSTRAINT `lib_borrow_record_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `lib_borrow_record_ibfk_2` FOREIGN KEY (`instance_id`) REFERENCES `lib_book_instance` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `lib_borrow_record_ibfk_3` FOREIGN KEY (`book_id`) REFERENCES `lib_book` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of lib_borrow_record
-- ----------------------------
INSERT INTO `lib_borrow_record` VALUES (400001, 2056339536813191169, 200001, 100001, '2026-05-05 19:46:41', '2026-06-04 19:46:41', NULL, 1, 'OVERDUE', '2026-05-05 19:46:41');
INSERT INTO `lib_borrow_record` VALUES (400002, 2056339536813191170, 200002, 100002, '2026-04-15 19:46:41', '2026-05-15 19:46:41', NULL, 0, 'BORROWING', '2026-04-15 19:46:41');
INSERT INTO `lib_borrow_record` VALUES (400003, 2056339536859328514, 200003, 100003, '2026-04-12 19:46:41', '2026-05-12 19:46:41', NULL, 1, 'OVERDUE', '2026-04-12 19:46:41');
INSERT INTO `lib_borrow_record` VALUES (400004, 2056339536859328515, 200004, 100004, '2026-04-13 19:46:41', '2026-05-13 19:46:41', NULL, 0, 'OVERDUE', '2026-04-13 19:46:41');
INSERT INTO `lib_borrow_record` VALUES (400005, 2056339536813191169, 200005, 100005, '2026-03-25 19:46:41', '2026-04-24 19:46:41', NULL, 0, 'OVERDUE', '2026-03-25 19:46:41');
INSERT INTO `lib_borrow_record` VALUES (400006, 2056339536813191170, 200006, 100006, '2026-04-25 19:46:41', '2026-05-25 19:46:41', NULL, 1, 'OVERDUE', '2026-04-25 19:46:41');
INSERT INTO `lib_borrow_record` VALUES (400007, 2056339536859328514, 200007, 100007, '2026-04-03 19:46:41', '2026-05-03 19:46:41', NULL, 1, 'OVERDUE', '2026-04-03 19:46:41');
INSERT INTO `lib_borrow_record` VALUES (400008, 2056339536859328515, 200008, 100008, '2026-05-05 19:46:41', '2026-06-04 19:46:41', NULL, 0, 'OVERDUE', '2026-05-05 19:46:41');
INSERT INTO `lib_borrow_record` VALUES (400009, 2056339536813191169, 200009, 100009, '2026-04-01 19:46:41', '2026-05-01 19:46:41', NULL, 1, 'OVERDUE', '2026-04-01 19:46:41');
INSERT INTO `lib_borrow_record` VALUES (400010, 2056339536813191170, 200010, 100010, '2026-04-25 19:46:41', '2026-05-25 19:46:41', NULL, 1, 'OVERDUE', '2026-04-25 19:46:41');
INSERT INTO `lib_borrow_record` VALUES (400011, 2056339536859328514, 200011, 100011, '2026-03-26 19:46:41', '2026-04-25 19:46:41', NULL, 1, 'OVERDUE', '2026-03-26 19:46:41');
INSERT INTO `lib_borrow_record` VALUES (400012, 2056339536859328515, 200012, 100012, '2026-04-04 19:46:41', '2026-05-04 19:46:41', NULL, 1, 'BORROWING', '2026-04-04 19:46:41');
INSERT INTO `lib_borrow_record` VALUES (400013, 2056339536813191169, 200013, 100013, '2026-04-26 19:46:41', '2026-05-26 19:46:41', '2026-05-22 19:46:41', 0, 'RETURNED', '2026-04-26 19:46:41');
INSERT INTO `lib_borrow_record` VALUES (400014, 2056339536813191170, 200014, 100014, '2026-05-12 19:46:41', '2026-06-11 19:46:41', '2026-06-01 19:46:41', 1, 'RETURNED', '2026-05-12 19:46:41');
INSERT INTO `lib_borrow_record` VALUES (400015, 2056339536859328514, 200015, 100015, '2026-04-18 19:46:41', '2026-05-18 19:46:41', NULL, 0, 'BORROWING', '2026-04-18 19:46:41');
INSERT INTO `lib_borrow_record` VALUES (400016, 2056339536859328515, 200016, 100016, '2026-03-26 19:46:41', '2026-04-25 19:46:41', '2026-04-22 19:46:41', 1, 'RETURNED', '2026-03-26 19:46:41');
INSERT INTO `lib_borrow_record` VALUES (400017, 2056339536813191169, 200017, 100017, '2026-04-05 19:46:41', '2026-05-05 19:46:41', '2026-04-26 19:46:41', 1, 'RETURNED', '2026-04-05 19:46:41');
INSERT INTO `lib_borrow_record` VALUES (400018, 2056339536813191170, 200018, 100018, '2026-03-31 19:46:41', '2026-04-30 19:46:41', '2026-04-27 19:46:41', 1, 'RETURNED', '2026-03-31 19:46:41');
INSERT INTO `lib_borrow_record` VALUES (400019, 2056339536859328514, 200019, 100019, '2026-05-13 19:46:41', '2026-06-12 19:46:41', NULL, 0, 'BORROWING', '2026-05-13 19:46:41');
INSERT INTO `lib_borrow_record` VALUES (400020, 2056339536859328515, 200020, 100020, '2026-04-05 19:46:41', '2026-05-05 19:46:41', NULL, 1, 'OVERDUE', '2026-04-05 19:46:41');

-- ----------------------------
-- Table structure for lib_checkin
-- ----------------------------
DROP TABLE IF EXISTS `lib_checkin`;
CREATE TABLE `lib_checkin`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `checkin_date` date NOT NULL,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_date`(`user_id` ASC, `checkin_date` ASC) USING BTREE,
  CONSTRAINT `lib_checkin_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of lib_checkin
-- ----------------------------
INSERT INTO `lib_checkin` VALUES (2056340944513888258, 2056339536813191170, '2026-05-18', '2026-05-18 19:47:41');

-- ----------------------------
-- Table structure for lib_fine
-- ----------------------------
DROP TABLE IF EXISTS `lib_fine`;
CREATE TABLE `lib_fine`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `borrow_record_id` bigint(20) NOT NULL,
  `amount` decimal(10, 2) NOT NULL,
  `paid` tinyint(4) NULL DEFAULT 0,
  `pay_time` datetime NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `borrow_record_id`(`borrow_record_id` ASC) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  CONSTRAINT `lib_fine_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `lib_fine_ibfk_2` FOREIGN KEY (`borrow_record_id`) REFERENCES `lib_borrow_record` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of lib_fine
-- ----------------------------

-- ----------------------------
-- Table structure for lib_knowledge_doc
-- ----------------------------
DROP TABLE IF EXISTS `lib_knowledge_doc`;
CREATE TABLE `lib_knowledge_doc`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `doc_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `doc_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `chunk_count` int(11) NULL DEFAULT 0,
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'PROCESSING' COMMENT 'PROCESSING/COMPLETED/FAILED',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of lib_knowledge_doc
-- ----------------------------

-- ----------------------------
-- Table structure for lib_reservation
-- ----------------------------
DROP TABLE IF EXISTS `lib_reservation`;
CREATE TABLE `lib_reservation`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `book_id` bigint(20) NOT NULL,
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'PENDING' COMMENT 'PENDING/FULFILLED/CANCELLED',
  `notify_status` tinyint(4) NULL DEFAULT 0,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `book_id`(`book_id` ASC) USING BTREE,
  INDEX `idx_user_book`(`user_id` ASC, `book_id` ASC) USING BTREE,
  CONSTRAINT `lib_reservation_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `lib_reservation_ibfk_2` FOREIGN KEY (`book_id`) REFERENCES `lib_book` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of lib_reservation
-- ----------------------------

-- ----------------------------
-- Table structure for lib_review
-- ----------------------------
DROP TABLE IF EXISTS `lib_review`;
CREATE TABLE `lib_review`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `book_id` bigint(20) NOT NULL,
  `rating` int(11) NULL DEFAULT 5 COMMENT '1-5',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `sentiment_score` double NULL DEFAULT NULL COMMENT '情感分析分数',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/REJECTED',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_book_review`(`user_id` ASC, `book_id` ASC) USING BTREE,
  INDEX `idx_book`(`book_id` ASC) USING BTREE,
  CONSTRAINT `lib_review_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `lib_review_ibfk_2` FOREIGN KEY (`book_id`) REFERENCES `lib_book` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of lib_review
-- ----------------------------
INSERT INTO `lib_review` VALUES (300001, 2056339536813191169, 100001, 5, '朋友们都推荐这本书，果然名不虚传。 这本书的细节处理得非常好，人物形象也很鲜明，值得一读再读。', 0.8575215199717751, 'APPROVED', '2026-04-18 19:46:41');
INSERT INTO `lib_review` VALUES (300002, 2056339536813191169, 100002, 5, '朋友们都推荐这本书，果然名不虚传。 这本书的细节处理得非常好，人物形象也很鲜明，值得一读再读。', 0.8950232551340759, 'APPROVED', '2026-04-22 19:46:41');
INSERT INTO `lib_review` VALUES (300003, 2056339536813191169, 100003, 3, '作者的文笔很好，故事情节跌宕起伏。 这本书的细节处理得非常好，人物形象也很鲜明，值得一读再读。', 0.8719251608813351, 'APPROVED', '2026-04-01 19:46:41');
INSERT INTO `lib_review` VALUES (300004, 2056339536813191169, 100004, 5, '作者的文笔很好，故事情节跌宕起伏。 这本书的细节处理得非常好，人物形象也很鲜明，值得一读再读。', 0.8946919933712532, 'APPROVED', '2026-04-16 19:46:41');
INSERT INTO `lib_review` VALUES (300005, 2056339536813191169, 100005, 4, '虽然开头有点慢，但后面越来越精彩。 这本书的细节处理得非常好，人物形象也很鲜明，值得一读再读。', 0.854476170193304, 'APPROVED', '2026-04-26 19:46:41');
INSERT INTO `lib_review` VALUES (300006, 2056339536813191170, 100006, 3, '非常适合闲暇时阅读，很治愈。 这本书的细节处理得非常好，人物形象也很鲜明，值得一读再读。', 0.7034741239796012, 'APPROVED', '2026-05-05 19:46:41');
INSERT INTO `lib_review` VALUES (300007, 2056339536813191170, 100007, 4, '这本书改变了我对很多事情的看法。 这本书的细节处理得非常好，人物形象也很鲜明，值得一读再读。', 0.9054866012241135, 'APPROVED', '2026-04-21 19:46:41');
INSERT INTO `lib_review` VALUES (300008, 2056339536813191170, 100008, 5, '非常适合闲暇时阅读，很治愈。 这本书的细节处理得非常好，人物形象也很鲜明，值得一读再读。', 0.9310306907903804, 'APPROVED', '2026-05-18 19:46:41');
INSERT INTO `lib_review` VALUES (300009, 2056339536813191170, 100009, 3, '这本书真是太棒了，强烈推荐！ 这本书的细节处理得非常好，人物形象也很鲜明，值得一读再读。', 0.9085421762117842, 'APPROVED', '2026-05-16 19:46:41');
INSERT INTO `lib_review` VALUES (300010, 2056339536813191170, 100010, 5, '期待作者的下一部作品！ 这本书的细节处理得非常好，人物形象也很鲜明，值得一读再读。', 0.8544537655753732, 'PENDING', '2026-04-25 19:46:41');
INSERT INTO `lib_review` VALUES (300011, 2056339536859328514, 100011, 5, '作者的文笔很好，故事情节跌宕起伏。 这本书的细节处理得非常好，人物形象也很鲜明，值得一读再读。', 0.8601672050011575, 'APPROVED', '2026-05-14 19:46:41');
INSERT INTO `lib_review` VALUES (300012, 2056339536859328514, 100012, 3, '期待作者的下一部作品！ 这本书的细节处理得非常好，人物形象也很鲜明，值得一读再读。', 0.8891678799797638, 'PENDING', '2026-05-12 19:46:41');
INSERT INTO `lib_review` VALUES (300013, 2056339536859328514, 100013, 3, '这本书改变了我对很多事情的看法。 这本书的细节处理得非常好，人物形象也很鲜明，值得一读再读。', 0.8978809588883285, 'APPROVED', '2026-04-20 19:46:41');
INSERT INTO `lib_review` VALUES (300014, 2056339536859328514, 100014, 5, '非常适合闲暇时阅读，很治愈。 这本书的细节处理得非常好，人物形象也很鲜明，值得一读再读。', 0.7709552371982835, 'APPROVED', '2026-04-09 19:46:41');
INSERT INTO `lib_review` VALUES (300015, 2056339536859328514, 100015, 4, '虽然开头有点慢，但后面越来越精彩。 这本书的细节处理得非常好，人物形象也很鲜明，值得一读再读。', 0.7473103439914253, 'APPROVED', '2026-04-19 19:46:41');
INSERT INTO `lib_review` VALUES (300016, 2056339536859328515, 100016, 3, '朋友们都推荐这本书，果然名不虚传。 这本书的细节处理得非常好，人物形象也很鲜明，值得一读再读。', 0.7283694016854576, 'PENDING', '2026-05-07 19:46:41');
INSERT INTO `lib_review` VALUES (300017, 2056339536859328515, 100017, 5, '非常适合闲暇时阅读，很治愈。 这本书的细节处理得非常好，人物形象也很鲜明，值得一读再读。', 0.9024083259877302, 'PENDING', '2026-04-18 19:46:41');
INSERT INTO `lib_review` VALUES (300018, 2056339536859328515, 100018, 4, '已经买了好几本送给朋友了。 这本书的细节处理得非常好，人物形象也很鲜明，值得一读再读。', 0.7531800255810732, 'APPROVED', '2026-04-05 19:46:41');
INSERT INTO `lib_review` VALUES (300019, 2056339536859328515, 100019, 4, '这是我今年读过的最好的书之一。 这本书的细节处理得非常好，人物形象也很鲜明，值得一读再读。', 0.8400876534175035, 'APPROVED', '2026-04-24 19:46:41');
INSERT INTO `lib_review` VALUES (300020, 2056339536859328515, 100020, 3, '作者的文笔很好，故事情节跌宕起伏。 这本书的细节处理得非常好，人物形象也很鲜明，值得一读再读。', 0.7641979561082715, 'APPROVED', '2026-03-30 19:46:41');
INSERT INTO `lib_review` VALUES (2056340944316755969, 2056339536813191170, 100001, 5, '冒烟测试书评，内容积极。', NULL, 'PENDING', '2026-05-18 19:47:41');

-- ----------------------------
-- Table structure for lib_seat
-- ----------------------------
DROP TABLE IF EXISTS `lib_seat`;
CREATE TABLE `lib_seat`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `room_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `seat_no` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `floor` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'AVAILABLE' COMMENT 'AVAILABLE/OCCUPIED/MAINTENANCE',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_room_seat`(`room_name` ASC, `seat_no` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of lib_seat
-- ----------------------------
INSERT INTO `lib_seat` VALUES (2056340700631887873, '测试阅览室', 'ROOM-测试阅览室', '7', 'AVAILABLE', '2026-05-18 19:46:43');
INSERT INTO `lib_seat` VALUES (2056346890224979969, '回归测试阅览室', 'ROOM-回归测试阅览室', '8', 'AVAILABLE', '2026-05-18 20:11:18');

-- ----------------------------
-- Table structure for lib_seat_booking
-- ----------------------------
DROP TABLE IF EXISTS `lib_seat_booking`;
CREATE TABLE `lib_seat_booking`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `seat_id` bigint(20) NOT NULL,
  `booking_date` date NOT NULL,
  `time_slot` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'e.g. 08:00-10:00',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'BOOKED' COMMENT 'BOOKED/CHECKED_IN/CANCELLED/COMPLETED',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_seat_slot`(`seat_id` ASC, `booking_date` ASC, `time_slot` ASC) USING BTREE,
  INDEX `idx_date`(`booking_date` ASC) USING BTREE,
  INDEX `idx_user_date`(`user_id` ASC, `booking_date` ASC) USING BTREE,
  CONSTRAINT `lib_seat_booking_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `lib_seat_booking_ibfk_2` FOREIGN KEY (`seat_id`) REFERENCES `lib_seat` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of lib_seat_booking
-- ----------------------------

-- ----------------------------
-- Table structure for lib_ticket
-- ----------------------------
DROP TABLE IF EXISTS `lib_ticket`;
CREATE TABLE `lib_ticket`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `ticket_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'LOST/COMPLAINT/SUGGESTION/OTHER',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'PENDING' COMMENT 'PENDING/PROCESSING/RESOLVED/CLOSED',
  `handler_id` bigint(20) NULL DEFAULT NULL,
  `reply_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  CONSTRAINT `lib_ticket_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of lib_ticket
-- ----------------------------

-- ----------------------------
-- Table structure for sys_config
-- ----------------------------
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `config_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `config_value` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `config_key`(`config_key` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_config
-- ----------------------------
INSERT INTO `sys_config` VALUES (1, 'borrow_max_days', '30', '最大借阅天数');
INSERT INTO `sys_config` VALUES (2, 'borrow_max_qty', '5', '最大借阅数量');
INSERT INTO `sys_config` VALUES (3, 'renew_max_times', '2', '最大续借次数');
INSERT INTO `sys_config` VALUES (4, 'fine_per_day', '0.5', '逾期每天罚款(元)');
INSERT INTO `sys_config` VALUES (5, 'credit_initial', '100', '初始信用分');
INSERT INTO `sys_config` VALUES (6, 'points_per_borrow', '1', '每次借书获得积分');

-- ----------------------------
-- Table structure for sys_dict
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict`;
CREATE TABLE `sys_dict`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `dict_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `dict_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `dict_value` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `sort_order` int(11) NULL DEFAULT 0,
  `status` tinyint(4) NULL DEFAULT 1,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_type_code`(`dict_type` ASC, `dict_code` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_dict
-- ----------------------------
INSERT INTO `sys_dict` VALUES (1, 'clc_category', 'A', '马克思主义、列宁主义、毛泽东思想', 1, 1);
INSERT INTO `sys_dict` VALUES (2, 'clc_category', 'B', '哲学', 2, 1);
INSERT INTO `sys_dict` VALUES (3, 'clc_category', 'C', '社会科学总论', 3, 1);
INSERT INTO `sys_dict` VALUES (4, 'clc_category', 'D', '政治、法律', 4, 1);
INSERT INTO `sys_dict` VALUES (5, 'clc_category', 'E', '军事', 5, 1);
INSERT INTO `sys_dict` VALUES (6, 'clc_category', 'F', '经济', 6, 1);
INSERT INTO `sys_dict` VALUES (7, 'clc_category', 'G', '文化、科学、教育、体育', 7, 1);
INSERT INTO `sys_dict` VALUES (8, 'clc_category', 'H', '语言、文字', 8, 1);
INSERT INTO `sys_dict` VALUES (9, 'clc_category', 'I', '文学', 9, 1);
INSERT INTO `sys_dict` VALUES (10, 'clc_category', 'J', '艺术', 10, 1);
INSERT INTO `sys_dict` VALUES (11, 'clc_category', 'K', '历史、地理', 11, 1);
INSERT INTO `sys_dict` VALUES (12, 'clc_category', 'N', '自然科学总论', 12, 1);
INSERT INTO `sys_dict` VALUES (13, 'clc_category', 'O', '数理科学和化学', 13, 1);
INSERT INTO `sys_dict` VALUES (14, 'clc_category', 'P', '天文学、地球科学', 14, 1);
INSERT INTO `sys_dict` VALUES (15, 'clc_category', 'Q', '生物科学', 15, 1);
INSERT INTO `sys_dict` VALUES (16, 'clc_category', 'R', '医药、卫生', 16, 1);
INSERT INTO `sys_dict` VALUES (17, 'clc_category', 'S', '农业科学', 17, 1);
INSERT INTO `sys_dict` VALUES (18, 'clc_category', 'T', '工业技术', 18, 1);
INSERT INTO `sys_dict` VALUES (19, 'clc_category', 'U', '交通运输', 19, 1);
INSERT INTO `sys_dict` VALUES (20, 'clc_category', 'V', '航空、航天', 20, 1);
INSERT INTO `sys_dict` VALUES (21, 'clc_category', 'X', '环境科学、安全科学', 21, 1);
INSERT INTO `sys_dict` VALUES (22, 'clc_category', 'Z', '综合性图书', 22, 1);
INSERT INTO `sys_dict` VALUES (23, 'ticket_type', 'LOST', '挂失', 1, 1);
INSERT INTO `sys_dict` VALUES (24, 'ticket_type', 'COMPLAINT', '投诉', 2, 1);
INSERT INTO `sys_dict` VALUES (25, 'ticket_type', 'SUGGESTION', '建议', 3, 1);
INSERT INTO `sys_dict` VALUES (26, 'ticket_type', 'OTHER', '其他', 4, 1);

-- ----------------------------
-- Table structure for sys_notification
-- ----------------------------
DROP TABLE IF EXISTS `sys_notification`;
CREATE TABLE `sys_notification`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `channel` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'SYSTEM' COMMENT 'SYSTEM/SMS/EMAIL',
  `is_read` tinyint(4) NULL DEFAULT 0,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_read`(`user_id` ASC, `is_read` ASC) USING BTREE,
  CONSTRAINT `sys_notification_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_notification
-- ----------------------------

-- ----------------------------
-- Table structure for sys_permission
-- ----------------------------
DROP TABLE IF EXISTS `sys_permission`;
CREATE TABLE `sys_permission`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `permission_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'menu/button',
  `parent_id` bigint(20) NULL DEFAULT 0,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `permission_key`(`permission_key` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_permission
-- ----------------------------
INSERT INTO `sys_permission` VALUES (1, '系统管理', 'sys:manage', 'menu', 0, '2026-05-18 19:39:13');
INSERT INTO `sys_permission` VALUES (2, '用户管理', 'sys:user', 'menu', 1, '2026-05-18 19:39:13');
INSERT INTO `sys_permission` VALUES (3, '图书管理', 'book:manage', 'menu', 0, '2026-05-18 19:39:13');
INSERT INTO `sys_permission` VALUES (4, '图书查询', 'book:query', 'button', 3, '2026-05-18 19:39:13');
INSERT INTO `sys_permission` VALUES (5, '图书新增', 'book:add', 'button', 3, '2026-05-18 19:39:13');
INSERT INTO `sys_permission` VALUES (6, '图书编辑', 'book:edit', 'button', 3, '2026-05-18 19:39:13');
INSERT INTO `sys_permission` VALUES (7, '图书删除', 'book:delete', 'button', 3, '2026-05-18 19:39:13');
INSERT INTO `sys_permission` VALUES (8, '借还管理', 'circulation:manage', 'menu', 0, '2026-05-18 19:39:13');
INSERT INTO `sys_permission` VALUES (9, '借书', 'circulation:borrow', 'button', 8, '2026-05-18 19:39:13');
INSERT INTO `sys_permission` VALUES (10, '还书', 'circulation:return', 'button', 8, '2026-05-18 19:39:13');
INSERT INTO `sys_permission` VALUES (11, '续借', 'circulation:renew', 'button', 8, '2026-05-18 19:39:13');
INSERT INTO `sys_permission` VALUES (12, '读者管理', 'reader:manage', 'menu', 0, '2026-05-18 19:39:13');
INSERT INTO `sys_permission` VALUES (13, '空间管理', 'space:manage', 'menu', 0, '2026-05-18 19:39:13');
INSERT INTO `sys_permission` VALUES (14, '活动管理', 'activity:manage', 'menu', 0, '2026-05-18 19:39:13');
INSERT INTO `sys_permission` VALUES (15, '社区管理', 'community:manage', 'menu', 0, '2026-05-18 19:39:13');
INSERT INTO `sys_permission` VALUES (16, '内容审核', 'review:audit', 'button', 15, '2026-05-18 19:39:13');
INSERT INTO `sys_permission` VALUES (17, 'AI管理', 'ai:manage', 'menu', 0, '2026-05-18 19:39:13');
INSERT INTO `sys_permission` VALUES (18, '知识库管理', 'knowledge:manage', 'button', 17, '2026-05-18 19:39:13');
INSERT INTO `sys_permission` VALUES (19, '字典管理', 'sys:dict', 'menu', 1, '2026-05-18 19:39:13');
INSERT INTO `sys_permission` VALUES (20, '配置管理', 'sys:config', 'menu', 1, '2026-05-18 19:39:13');
INSERT INTO `sys_permission` VALUES (21, '工单管理', 'ticket:manage', 'menu', 0, '2026-05-18 19:39:13');

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `role_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `role_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `role_code`(`role_code` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role
-- ----------------------------
INSERT INTO `sys_role` VALUES (1, 'ADMIN', '超级管理员', '2026-05-18 19:39:13');
INSERT INTO `sys_role` VALUES (2, 'CATALOGER', '采编馆员', '2026-05-18 19:39:13');
INSERT INTO `sys_role` VALUES (3, 'CIRCULATION', '流通馆员', '2026-05-18 19:39:13');
INSERT INTO `sys_role` VALUES (4, 'READER', '普通读者', '2026-05-18 19:39:13');

-- ----------------------------
-- Table structure for sys_role_permission
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_permission`;
CREATE TABLE `sys_role_permission`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `role_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `permission_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_role`(`role_code` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role_permission
-- ----------------------------
INSERT INTO `sys_role_permission` VALUES (1, 'ADMIN', 'activity:manage');
INSERT INTO `sys_role_permission` VALUES (2, 'ADMIN', 'ai:manage');
INSERT INTO `sys_role_permission` VALUES (3, 'ADMIN', 'book:add');
INSERT INTO `sys_role_permission` VALUES (4, 'ADMIN', 'book:delete');
INSERT INTO `sys_role_permission` VALUES (5, 'ADMIN', 'book:edit');
INSERT INTO `sys_role_permission` VALUES (6, 'ADMIN', 'book:manage');
INSERT INTO `sys_role_permission` VALUES (7, 'ADMIN', 'book:query');
INSERT INTO `sys_role_permission` VALUES (8, 'ADMIN', 'circulation:borrow');
INSERT INTO `sys_role_permission` VALUES (9, 'ADMIN', 'circulation:manage');
INSERT INTO `sys_role_permission` VALUES (10, 'ADMIN', 'circulation:renew');
INSERT INTO `sys_role_permission` VALUES (11, 'ADMIN', 'circulation:return');
INSERT INTO `sys_role_permission` VALUES (12, 'ADMIN', 'community:manage');
INSERT INTO `sys_role_permission` VALUES (13, 'ADMIN', 'knowledge:manage');
INSERT INTO `sys_role_permission` VALUES (14, 'ADMIN', 'reader:manage');
INSERT INTO `sys_role_permission` VALUES (15, 'ADMIN', 'review:audit');
INSERT INTO `sys_role_permission` VALUES (16, 'ADMIN', 'space:manage');
INSERT INTO `sys_role_permission` VALUES (17, 'ADMIN', 'sys:config');
INSERT INTO `sys_role_permission` VALUES (18, 'ADMIN', 'sys:dict');
INSERT INTO `sys_role_permission` VALUES (19, 'ADMIN', 'sys:manage');
INSERT INTO `sys_role_permission` VALUES (20, 'ADMIN', 'sys:user');
INSERT INTO `sys_role_permission` VALUES (21, 'ADMIN', 'ticket:manage');

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `password` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `avatar` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'READER' COMMENT 'ADMIN/READER/CATALOGER/CIRCULATION',
  `credit_score` int(11) NULL DEFAULT 100 COMMENT '信用分',
  `points` int(11) NULL DEFAULT 0 COMMENT '积分',
  `status` tinyint(4) NULL DEFAULT 1,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE,
  INDEX `idx_username`(`username` ASC) USING BTREE,
  INDEX `idx_role`(`role` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (2056339536813191169, 'admin', 'admin123', '系统管理员', NULL, NULL, NULL, 'ADMIN', 100, 0, 1, '2026-05-18 19:42:05', '2026-05-18 19:42:05');
INSERT INTO `sys_user` VALUES (2056339536813191170, 'reader', 'reader123', '测试读者', NULL, NULL, NULL, 'READER', 100, 0, 1, '2026-05-18 19:42:05', '2026-05-18 19:42:05');
INSERT INTO `sys_user` VALUES (2056339536859328514, 'cataloger', 'cataloger123', '采编馆员', NULL, NULL, NULL, 'CATALOGER', 100, 0, 1, '2026-05-18 19:42:05', '2026-05-18 19:42:05');
INSERT INTO `sys_user` VALUES (2056339536859328515, 'circulation', 'circulation123', '流通馆员', NULL, NULL, NULL, 'CIRCULATION', 100, 0, 1, '2026-05-18 19:42:05', '2026-05-18 19:42:05');

SET FOREIGN_KEY_CHECKS = 1;
