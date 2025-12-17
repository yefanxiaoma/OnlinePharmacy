/*
 Navicat Premium Data Transfer

 Source Server         : 本地连接mysql
 Source Server Type    : MySQL
 Source Server Version : 80036
 Source Host           : localhost:3306
 Source Schema         : pharmacy

 Target Server Type    : MySQL
 Target Server Version : 80036
 File Encoding         : 65001

 Date: 23/04/2025 20:34:01
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for drugdrugtype
-- ----------------------------
DROP TABLE IF EXISTS `drugdrugtype`;
CREATE TABLE `drugdrugtype`  (
  `ddt_id` int NOT NULL AUTO_INCREMENT,
  `medication_f_id` int NULL DEFAULT NULL,
  `type_f_id` int NULL DEFAULT NULL,
  PRIMARY KEY (`ddt_id`) USING BTREE,
  INDEX `medication_id`(`medication_f_id` ASC) USING BTREE,
  INDEX `type_id`(`type_f_id` ASC) USING BTREE,
  CONSTRAINT `drugdrugtype_ibfk_1` FOREIGN KEY (`medication_f_id`) REFERENCES `medication` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `drugdrugtype_ibfk_2` FOREIGN KEY (`type_f_id`) REFERENCES `medicationtype` (`type_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 20 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of drugdrugtype
-- ----------------------------
INSERT INTO `drugdrugtype` VALUES (1, 1, 2);
INSERT INTO `drugdrugtype` VALUES (2, 2, 2);
INSERT INTO `drugdrugtype` VALUES (3, 3, 1);
INSERT INTO `drugdrugtype` VALUES (4, 4, 1);
INSERT INTO `drugdrugtype` VALUES (5, 5, 4);
INSERT INTO `drugdrugtype` VALUES (6, 6, 3);
INSERT INTO `drugdrugtype` VALUES (7, 9, 6);
INSERT INTO `drugdrugtype` VALUES (8, 8, 8);
INSERT INTO `drugdrugtype` VALUES (9, 3, 4);
INSERT INTO `drugdrugtype` VALUES (15, 9, 3);
INSERT INTO `drugdrugtype` VALUES (20, 3, 7);

-- ----------------------------
-- Table structure for favorites
-- ----------------------------
DROP TABLE IF EXISTS `favorites`;
CREATE TABLE `favorites`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  `user_id` int NOT NULL COMMENT '用户ID',
  `medication_id` int NOT NULL COMMENT '药品ID',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '收藏时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `user_medication_unique`(`user_id` ASC, `medication_id` ASC) USING BTREE COMMENT '用户和药品唯一索引',
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_medication_id`(`medication_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 23 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '药品收藏表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of favorites
-- ----------------------------
INSERT INTO `favorites` VALUES (4, 1, 4, '2025-04-06 01:25:07');
INSERT INTO `favorites` VALUES (15, 23, 3, '2025-04-06 20:43:41');
INSERT INTO `favorites` VALUES (16, 23, 1, '2025-04-06 20:43:47');
INSERT INTO `favorites` VALUES (17, 23, 5, '2025-04-06 20:43:50');
INSERT INTO `favorites` VALUES (18, 1, 2, '2025-04-06 22:56:14');
INSERT INTO `favorites` VALUES (19, 1, 3, '2025-04-10 15:21:00');
INSERT INTO `favorites` VALUES (23, 1, 15, '2025-04-16 16:33:15');

-- ----------------------------
-- Table structure for medication
-- ----------------------------
DROP TABLE IF EXISTS `medication`;
CREATE TABLE `medication`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '药品名称',
  `generic_name` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '通用名',
  `dosage_form` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '剂型（如片剂、胶囊、液体等）',
  `route_of_administration` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '给药途径（如口服、注射等）',
  `expiry_date` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '有效期',
  `price` decimal(10, 2) NULL DEFAULT NULL COMMENT '价格',
  `manufacturer` varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '生产厂家',
  `specification` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '规格',
  `stock_quantity` int NULL DEFAULT NULL COMMENT '库存数量',
  `description` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL COMMENT '药品描述',
  `power` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL COMMENT '药品功能',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '记录创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '记录更新时间',
  `image` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '药品图片',
  `status` tinyint NOT NULL COMMENT '状态(0-下架 1-上架)',
  `version` int NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  `deleted` tinyint NOT NULL COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of medication
-- ----------------------------
INSERT INTO `medication` VALUES (1, '六味地黄丸(水蜜丸)', '六味地黄丸', '片剂', '口服', '48月', 13.50, '北京同仁堂科技发展股份有限公司制药厂', '360丸', 15, '熟地黄、酒萸肉、牡丹皮、山药、茯苓、泽泻。辅料为蜂蜜。', '滋阴补肾。用于肾阴亏损，头晕耳鸣，腰膝酸软，骨蒸潮热，盗汗遗精', '2024-09-05 20:31:43', '2025-04-19 19:01:16', '六味地黄丸.jpg', 1, 8, 0);
INSERT INTO `medication` VALUES (2, '金水宝胶囊(金水宝)', '金水宝胶囊', '片剂', '口服', '36月', 51.10, '江西金水宝制药有限公司', '0.33g*63粒', 0, '发酵虫草菌粉', '补益肺肾两虚，精气不足，久咳虚喘，神疲乏力，不寐健忘，腰膝酸软，月经不调，阳痿早泄；慢性支气管炎见上述证候者', '2024-09-05 20:37:46', '2025-04-16 16:05:34', '金水宝胶囊.jpg', 1, 13, 0);
INSERT INTO `medication` VALUES (3, '感冒灵颗粒(999)', '感冒灵颗粒', '颗粒', '开水冲服', '24月', 29.80, '惠州市九惠制药股份有限公司', '10g*9袋', 1, '三叉苦、金盏银盘、野菊花、岗梅、咖啡因、对乙酰氨基酚、马来酸氯苯那敏、薄荷素油。辅料为蔗糖', '感冒引起的头痛,发热,鼻塞,流涕,咽痛等', '2024-09-10 22:19:07', '2025-04-17 23:07:23', '感冒灵.jpg', 1, 14, 0);
INSERT INTO `medication` VALUES (4, '抗病毒颗粒(丽珠)', '抗病毒颗粒', '颗粒', '开水冲服', '24月', 38.50, '四川光大制药有限公司', '9g*20袋/盒', 6, '板蓝根、连翘、石膏、如母、芦根、地黄、广藿香、石菖蒲、郁金', '清热祛湿，凉血解毒。用于风热感冒，上呼吸道感染，流感', '2024-09-10 22:20:46', '2025-04-16 16:05:36', '抗病毒颗粒.jpg', 0, 6, 0);
INSERT INTO `medication` VALUES (5, '龙牡壮骨颗粒(龙牡)', '龙牡壮骨颗粒', '颗粒', '开水冲服', '36月', 74.50, '健民药业集团股份有限公司', '5g*30袋', 69, '党参、黄芪、山麦冬、醋龟甲、炒白术、山药、醋南五味子、龙骨、煅牡蛎、茯苓、大枣、甘草、乳酸钙、炒鸡内金、维生素D2、葡萄糖酸钙。辅料为蔗糖、菠萝萃取液', '强筋壮骨，和胃健脾。用于治疗和预防小儿佝偻病、软骨病；对小儿多汗、夜惊、食欲不振、消化不良、发育迟缓也有治疗作用', '2024-09-10 23:26:12', '2025-04-16 16:05:36', '龙牡壮骨颗粒.jpg', 1, 4, 0);
INSERT INTO `medication` VALUES (6, '逍遥丸(九芝堂)', '逍遥丸', '栓剂', '口服', '36月', 24.80, '九芝堂股份有限公司', '360丸', 102, '柴胡、当归、白芍、炒白术、茯苓、炙甘草、薄荷。辅料为生姜、饴糖', '疏肝健脾，养血调经。用于肝郁脾虚所致的郁闷不舒、胸胁胀痛、头晕目眩、食欲减退、月经不调', '2024-09-10 23:27:48', '2025-04-16 16:05:37', '逍遥丸.jpg', 1, 0, 0);
INSERT INTO `medication` VALUES (8, '参苓白术散(同仁堂)', '参苓白术散', '颗粒', '口服', '48月', 35.70, '北京同仁堂股份有限公司同仁堂制药厂', '12g*10袋', 101, '白扁豆、白术、茯苓、甘草、桔梗、莲子、人参、砂仁、山药、薏苡仁。', '白扁豆、白术、茯苓、甘草、桔梗、莲子、人参、砂仁、山药、薏苡仁。', '2024-10-09 20:52:07', '2025-04-16 16:05:37', 'senling.png', 1, 3, 0);
INSERT INTO `medication` VALUES (9, '清血八味片(蒙奇)', '清血八味片', '片剂', '口服', '36月', 375.00, '内蒙古蒙奇药业有限公司', '0.5*120片', 10, '寒水石（凉制）、紫草、土木香、人工牛黄、栀子、瞿麦、石膏、甘草；辅料为淀粉', '清讧血，用于血热头痛，口渴目赤，中暑', '2024-10-09 22:55:51', '2025-04-16 16:05:38', 'qingxuebawei.jpg', 1, 3, 0);
INSERT INTO `medication` VALUES (15, '枸杞茶', '枸杞茶', '固体', '热水冲服', '48月', 77.23, '江西国翔中药饮片有限公司', '10g*10包', 20, '枸杞', '补肾、保健', '2024-10-25 00:23:02', '2025-04-16 16:33:34', 'gouqicha.jpg', 1, 0, 1);
INSERT INTO `medication` VALUES (16, '肾宝片(汇仁)', '肾宝片', '固体颗粒', '口服', '36月', 292.00, '江西汇仁药业股份有限公司', '126片*1瓶', 30, '淫羊藿、葫芦巴、金樱子、熟地黄、补骨脂、蛇床子、制何首乌、肉苁蓉、枸杞子、菟丝子、五味子、覆盆子、黄芪、红参、白术、山药、茯苓、当归、川穹、小茴香、车前子、灸甘草。辅料为羟丙基纤维素、硬脂酸镁、二氧化硅、糊精、乙醇。', '调和阴阳，温阳补肾，扶正固本。用于腰腿酸痛，精神不振，夜尿频多，畏寒怕冷，妇女白带清稀。', '2025-04-13 15:31:40', '2025-04-16 16:05:39', 'shenbaopian1.jpg', 1, 0, 0);
INSERT INTO `medication` VALUES (17, '复方阿胶(东阿阿胶)', '复方阿胶', '液体', '口服', '36月', 299.00, '东阿阿胶股份有限公司', '20ml*48支', 10, '阿胶、红参、熟地黄、党参、山楂。', '补气养血。用于气血两虚，头晕目眩，心悸失眠，食欲不振及贫血。', '2025-04-13 16:01:17', '2025-04-16 16:05:40', 'fufangejiao1.jpg', 1, 0, 0);
INSERT INTO `medication` VALUES (18, '二陈丸(佛慈)', '二陈丸', '固体', '口服', '60月', 22.50, '兰州佛慈制药股份有限公司', '200丸', 20, '陈皮、半夏（制）、茯苓、甘草、生姜、辅料为饴糖、活性炭。', '燥湿化痰，理气和胃。用于痰湿停滞导致的咳嗽痰多，胸脘胀闷，恶心呕吐。', '2025-04-13 16:04:28', '2025-04-16 16:05:43', 'erchenwan1.jpg', 1, 0, 0);

-- ----------------------------
-- Table structure for medicationtype
-- ----------------------------
DROP TABLE IF EXISTS `medicationtype`;
CREATE TABLE `medicationtype`  (
  `type_id` int NOT NULL AUTO_INCREMENT,
  `type_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL,
  PRIMARY KEY (`type_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of medicationtype
-- ----------------------------
INSERT INTO `medicationtype` VALUES (1, '日常用药', '感冒发烧 清热解毒 抗菌消炎 耳鼻喉用药');
INSERT INTO `medicationtype` VALUES (2, '男科用药', '阳痿早泄 补肾益精 前列腺炎 解酒护肝');
INSERT INTO `medicationtype` VALUES (3, '妇科用药', '调经养颜 妇科炎症 避孕药 乳腺增生');
INSERT INTO `medicationtype` VALUES (4, '儿科用药', '儿童肠胃 儿童咳嗽 蚊虫叮咬 健脑益智');
INSERT INTO `medicationtype` VALUES (5, '滋补保健', '缓解疲劳 滋补调养 调节三高 骨骼健康');
INSERT INTO `medicationtype` VALUES (6, '心血管科', '高血压 高血脂 冠心病 心绞痛 脉管炎');
INSERT INTO `medicationtype` VALUES (7, '糖尿病科', '风湿关节病 痛风 颈椎腰椎病 跌打损伤');
INSERT INTO `medicationtype` VALUES (8, '肝胆科药', '肝硬化 胆囊炎 胆结石 护肝保肝');

-- ----------------------------
-- Table structure for menu
-- ----------------------------
DROP TABLE IF EXISTS `menu`;
CREATE TABLE `menu`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `menuCode` varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '菜单编码',
  `menuName` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '菜单名字',
  `menuLevel` varchar(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '菜单级别',
  `menuParentCode` varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '菜单的父code',
  `menuClick` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '点击触发的函数',
  `menuRight` varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '权限 0为超级管理员，1为管理员',
  `menuComponent` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `menuIcon` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of menu
-- ----------------------------
INSERT INTO `menu` VALUES (1, '001', '管理员管理', '1', NULL, 'Admin', '0', 'adminmanage/AdminManage.vue', 'el-icon-s-custom');
INSERT INTO `menu` VALUES (2, '002', '用户管理', '1', NULL, 'User', '0,1', 'usermanage/UserManage.vue', 'el-icon-user-solid');
INSERT INTO `menu` VALUES (3, '003', '药品管理', '1', NULL, 'Medication', '0,1', 'medication/MedicationManage.vue', 'el-icon-s-goods');
INSERT INTO `menu` VALUES (4, '004', '分类管理', '1', NULL, 'MedicationType', '0,1', 'typemanage/TypeManage.vue', 'el-icon-s-management');
INSERT INTO `menu` VALUES (5, '005', '菜单管理', '1', NULL, 'Menu', '0', 'menumanage/MenuManage.vue', 'el-icon-menu');
INSERT INTO `menu` VALUES (7, '006', '订单管理', '1', NULL, 'Orders', '0,1', 'ordersmanage/OrdersManage.vue', 'el-icon-s-order');
INSERT INTO `menu` VALUES (8, '007', '药品归类', '1', NULL, 'Classify', '0,1', 'classify/Classify.vue', 'el-icon-s-management');

-- ----------------------------
-- Table structure for order_items
-- ----------------------------
DROP TABLE IF EXISTS `order_items`;
CREATE TABLE `order_items`  (
  `order_item_id` int NOT NULL AUTO_INCREMENT,
  `order_id` int NOT NULL,
  `medication_id` int NOT NULL,
  `quantity` int NOT NULL,
  `price` decimal(10, 2) NOT NULL,
  `total_price` decimal(10, 2) NOT NULL,
  PRIMARY KEY (`order_item_id`) USING BTREE,
  INDEX `order_id`(`order_id` ASC) USING BTREE,
  INDEX `medication_id`(`medication_id` ASC) USING BTREE,
  CONSTRAINT `order_items_ibfk_2` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `order_items_ibfk_3` FOREIGN KEY (`medication_id`) REFERENCES `medication` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 132 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of order_items
-- ----------------------------
INSERT INTO `order_items` VALUES (1, 2, 2, 2, 64.50, 129.00);
INSERT INTO `order_items` VALUES (2, 3, 6, 2, 24.80, 49.60);
INSERT INTO `order_items` VALUES (3, 4, 1, 3, 13.50, 40.50);
INSERT INTO `order_items` VALUES (4, 5, 4, 3, 38.50, 115.50);
INSERT INTO `order_items` VALUES (5, 6, 5, 2, 74.50, 149.00);
INSERT INTO `order_items` VALUES (6, 7, 4, 1, 38.50, 38.50);
INSERT INTO `order_items` VALUES (7, 7, 2, 2, 64.50, 129.00);
INSERT INTO `order_items` VALUES (8, 10, 4, 2, 38.50, 77.00);
INSERT INTO `order_items` VALUES (9, 10, 5, 3, 74.50, 223.50);
INSERT INTO `order_items` VALUES (10, 11, 1, 1, 13.50, 13.50);
INSERT INTO `order_items` VALUES (11, 11, 2, 1, 64.50, 64.50);
INSERT INTO `order_items` VALUES (12, 11, 3, 1, 29.80, 29.80);
INSERT INTO `order_items` VALUES (13, 12, 3, 1, 29.80, 29.80);
INSERT INTO `order_items` VALUES (16, 14, 4, 1, 38.50, 38.50);
INSERT INTO `order_items` VALUES (17, 14, 3, 2, 29.80, 59.60);
INSERT INTO `order_items` VALUES (18, 20, 3, 2, 29.80, 59.60);
INSERT INTO `order_items` VALUES (20, 22, 2, 200, 64.50, 12900.00);
INSERT INTO `order_items` VALUES (21, 22, 3, 2, 29.80, 59.60);
INSERT INTO `order_items` VALUES (22, 22, 9, 2, 375.00, 750.00);
INSERT INTO `order_items` VALUES (23, 23, 5, 80, 74.50, 5960.00);
INSERT INTO `order_items` VALUES (24, 24, 5, 79, 74.50, 5885.50);
INSERT INTO `order_items` VALUES (25, 25, 5, 80, 74.50, 5960.00);
INSERT INTO `order_items` VALUES (26, 26, 3, 33, 29.80, 983.40);
INSERT INTO `order_items` VALUES (27, 27, 3, 400, 29.80, 11920.00);
INSERT INTO `order_items` VALUES (28, 27, 5, 2, 74.50, 149.00);
INSERT INTO `order_items` VALUES (29, 27, 9, 2, 375.00, 750.00);
INSERT INTO `order_items` VALUES (30, 28, 2, 1, 64.50, 64.50);
INSERT INTO `order_items` VALUES (31, 29, 2, 3, 64.50, 193.50);
INSERT INTO `order_items` VALUES (32, 30, 4, 1, 38.50, 38.50);
INSERT INTO `order_items` VALUES (33, 31, 8, 1, 35.70, 35.70);
INSERT INTO `order_items` VALUES (34, 32, 3, 2, 29.80, 59.60);
INSERT INTO `order_items` VALUES (35, 33, 1, 3, 13.50, 40.50);
INSERT INTO `order_items` VALUES (36, 34, 3, 2, 29.80, 59.60);
INSERT INTO `order_items` VALUES (37, 35, 4, 1, 38.50, 38.50);
INSERT INTO `order_items` VALUES (38, 35, 3, 2, 29.80, 59.60);
INSERT INTO `order_items` VALUES (39, 36, 4, 1, 38.50, 38.50);
INSERT INTO `order_items` VALUES (40, 37, 2, 5, 64.50, 322.50);
INSERT INTO `order_items` VALUES (41, 38, 6, 1, 24.80, 24.80);
INSERT INTO `order_items` VALUES (42, 39, 2, 2, 64.50, 129.00);
INSERT INTO `order_items` VALUES (43, 40, 3, 1, 29.80, 29.80);
INSERT INTO `order_items` VALUES (44, 41, 3, 3, 29.80, 89.40);
INSERT INTO `order_items` VALUES (45, 41, 2, 1, 64.50, 64.50);
INSERT INTO `order_items` VALUES (46, 42, 8, 3, 35.70, 107.10);
INSERT INTO `order_items` VALUES (47, 43, 3, 1, 29.80, 29.80);
INSERT INTO `order_items` VALUES (48, 44, 4, 2, 38.50, 77.00);
INSERT INTO `order_items` VALUES (49, 45, 6, 1, 24.80, 24.80);
INSERT INTO `order_items` VALUES (50, 46, 6, 1, 24.80, 24.80);
INSERT INTO `order_items` VALUES (51, 47, 3, 2, 29.80, 59.60);
INSERT INTO `order_items` VALUES (52, 47, 1, 1, 13.50, 13.50);
INSERT INTO `order_items` VALUES (53, 47, 8, 1, 35.70, 35.70);
INSERT INTO `order_items` VALUES (54, 48, 3, 1, 29.80, 29.80);
INSERT INTO `order_items` VALUES (55, 49, 1, 1, 13.50, 13.50);
INSERT INTO `order_items` VALUES (56, 50, 8, 1, 35.70, 35.70);
INSERT INTO `order_items` VALUES (57, 51, 4, 2, 38.50, 77.00);
INSERT INTO `order_items` VALUES (58, 52, 4, 2, 38.50, 77.00);
INSERT INTO `order_items` VALUES (59, 53, 4, 1, 38.50, 38.50);
INSERT INTO `order_items` VALUES (60, 53, 3, 1, 29.80, 29.80);
INSERT INTO `order_items` VALUES (61, 54, 4, 1, 38.50, 38.50);
INSERT INTO `order_items` VALUES (62, 54, 6, 1, 24.80, 24.80);
INSERT INTO `order_items` VALUES (63, 54, 3, 1, 29.80, 29.80);
INSERT INTO `order_items` VALUES (64, 55, 6, 1, 24.80, 24.80);
INSERT INTO `order_items` VALUES (65, 55, 3, 1, 29.80, 29.80);
INSERT INTO `order_items` VALUES (66, 55, 4, 1, 38.50, 38.50);
INSERT INTO `order_items` VALUES (67, 56, 4, 1, 38.50, 38.50);
INSERT INTO `order_items` VALUES (68, 56, 6, 1, 24.80, 24.80);
INSERT INTO `order_items` VALUES (69, 57, 2, 3, 64.50, 193.50);
INSERT INTO `order_items` VALUES (70, 58, 2, 3, 64.50, 193.50);
INSERT INTO `order_items` VALUES (71, 59, 2, 1, 64.50, 64.50);
INSERT INTO `order_items` VALUES (72, 60, 3, 2, 29.80, 59.60);
INSERT INTO `order_items` VALUES (73, 61, 4, 1, 38.50, 38.50);
INSERT INTO `order_items` VALUES (74, 62, 3, 1, 29.80, 29.80);
INSERT INTO `order_items` VALUES (75, 63, 4, 2, 38.50, 77.00);
INSERT INTO `order_items` VALUES (76, 63, 1, 1, 13.50, 13.50);
INSERT INTO `order_items` VALUES (77, 64, 2, 1, 64.50, 64.50);
INSERT INTO `order_items` VALUES (78, 65, 4, 1, 38.50, 38.50);
INSERT INTO `order_items` VALUES (79, 65, 2, 1, 64.50, 64.50);
INSERT INTO `order_items` VALUES (80, 66, 2, 1, 64.50, 64.50);
INSERT INTO `order_items` VALUES (81, 66, 4, 1, 38.50, 38.50);
INSERT INTO `order_items` VALUES (82, 67, 2, 1, 64.50, 64.50);
INSERT INTO `order_items` VALUES (83, 67, 4, 1, 38.50, 38.50);
INSERT INTO `order_items` VALUES (84, 68, 3, 2, 29.80, 59.60);
INSERT INTO `order_items` VALUES (85, 68, 1, 1, 13.50, 13.50);
INSERT INTO `order_items` VALUES (86, 69, 2, 1, 64.50, 64.50);
INSERT INTO `order_items` VALUES (87, 70, 4, 1, 38.50, 38.50);
INSERT INTO `order_items` VALUES (88, 71, 2, 1, 64.50, 64.50);
INSERT INTO `order_items` VALUES (89, 72, 4, 1, 38.50, 38.50);
INSERT INTO `order_items` VALUES (90, 73, 3, 1, 29.80, 29.80);
INSERT INTO `order_items` VALUES (91, 74, 3, 1, 29.80, 29.80);
INSERT INTO `order_items` VALUES (92, 75, 2, 1, 64.50, 64.50);
INSERT INTO `order_items` VALUES (93, 76, 2, 1, 64.50, 64.50);
INSERT INTO `order_items` VALUES (94, 77, 2, 1, 64.50, 64.50);
INSERT INTO `order_items` VALUES (95, 78, 4, 1, 38.50, 38.50);
INSERT INTO `order_items` VALUES (96, 79, 2, 1, 64.50, 64.50);
INSERT INTO `order_items` VALUES (97, 80, 4, 1, 38.50, 38.50);
INSERT INTO `order_items` VALUES (98, 81, 2, 1, 64.50, 64.50);
INSERT INTO `order_items` VALUES (99, 82, 4, 1, 38.50, 38.50);
INSERT INTO `order_items` VALUES (100, 83, 3, 1, 29.80, 29.80);
INSERT INTO `order_items` VALUES (101, 84, 4, 1, 38.50, 38.50);
INSERT INTO `order_items` VALUES (102, 85, 2, 1, 64.50, 64.50);
INSERT INTO `order_items` VALUES (103, 86, 2, 1, 64.50, 64.50);
INSERT INTO `order_items` VALUES (104, 87, 2, 2, 64.50, 129.00);
INSERT INTO `order_items` VALUES (105, 88, 2, 2, 64.50, 129.00);
INSERT INTO `order_items` VALUES (106, 89, 1, 3, 13.50, 40.50);
INSERT INTO `order_items` VALUES (107, 90, 9, 2, 375.00, 750.00);
INSERT INTO `order_items` VALUES (108, 90, 5, 4, 74.50, 298.00);
INSERT INTO `order_items` VALUES (109, 90, 8, 1, 35.70, 35.70);
INSERT INTO `order_items` VALUES (110, 90, 3, 3, 29.80, 89.40);
INSERT INTO `order_items` VALUES (111, 91, 3, 3, 29.80, 89.40);
INSERT INTO `order_items` VALUES (112, 91, 5, 4, 74.50, 298.00);
INSERT INTO `order_items` VALUES (113, 91, 8, 1, 35.70, 35.70);
INSERT INTO `order_items` VALUES (114, 91, 9, 2, 375.00, 750.00);
INSERT INTO `order_items` VALUES (115, 92, 3, 3, 29.80, 89.40);
INSERT INTO `order_items` VALUES (116, 92, 9, 2, 375.00, 750.00);
INSERT INTO `order_items` VALUES (117, 92, 5, 4, 74.50, 298.00);
INSERT INTO `order_items` VALUES (118, 92, 8, 1, 35.70, 35.70);
INSERT INTO `order_items` VALUES (119, 93, 1, 1, 13.50, 13.50);
INSERT INTO `order_items` VALUES (120, 93, 3, 1, 29.80, 29.80);
INSERT INTO `order_items` VALUES (121, 94, 1, 1, 13.50, 13.50);
INSERT INTO `order_items` VALUES (122, 95, 1, 1, 13.50, 13.50);
INSERT INTO `order_items` VALUES (123, 96, 1, 1, 13.50, 13.50);
INSERT INTO `order_items` VALUES (124, 97, 3, 1, 29.80, 29.80);
INSERT INTO `order_items` VALUES (125, 98, 1, 1, 13.50, 13.50);
INSERT INTO `order_items` VALUES (126, 99, 3, 1, 29.80, 29.80);
INSERT INTO `order_items` VALUES (127, 100, 3, 1, 29.80, 29.80);
INSERT INTO `order_items` VALUES (128, 100, 1, 1, 13.50, 13.50);
INSERT INTO `order_items` VALUES (129, 101, 5, 1, 74.50, 74.50);
INSERT INTO `order_items` VALUES (130, 102, 3, 1, 29.80, 29.80);
INSERT INTO `order_items` VALUES (131, 103, 3, 1, 29.80, 29.80);
INSERT INTO `order_items` VALUES (132, 104, 3, 1, 29.80, 29.80);

-- ----------------------------
-- Table structure for orders
-- ----------------------------
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders`  (
  `order_id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `order_date` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `status` int NOT NULL COMMENT '0待付款，1待发货，2待收货，3待评价，4已取消，5已超时',
  `total_price` decimal(10, 2) NOT NULL,
  `useraddress_id` int NOT NULL,
  `number` int NOT NULL COMMENT '地址修改次数',
  `expire_time` datetime NULL DEFAULT NULL COMMENT '订单超时时间',
  `pay_time` datetime NULL DEFAULT NULL COMMENT '付款时间',
  `deliver_time` datetime NULL DEFAULT NULL COMMENT '发货时间',
  `complete_time` datetime NULL DEFAULT NULL COMMENT '完成时间',
  PRIMARY KEY (`order_id`) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  INDEX `useraddress_id`(`useraddress_id` ASC) USING BTREE,
  CONSTRAINT `orders_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `orders_ibfk_2` FOREIGN KEY (`useraddress_id`) REFERENCES `user_address` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 104 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of orders
-- ----------------------------
INSERT INTO `orders` VALUES (2, 1, '2024-10-06 15:01:45', 3, 129.00, 25, 0, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (3, 16, '2024-10-06 15:14:31', 2, 49.60, 12, 2, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (4, 16, '2024-10-06 15:18:14', 3, 40.50, 12, 2, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (5, 16, '2024-10-06 15:20:34', 2, 115.50, 12, 0, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (6, 16, '2024-10-06 15:21:23', 3, 149.00, 12, 2, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (7, 16, '2024-10-06 15:22:37', 3, 167.50, 12, 2, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (10, 16, '2024-10-07 16:45:56', 2, 300.50, 12, 0, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (11, 16, '2024-10-07 19:27:22', 2, 107.80, 12, 2, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (12, 16, '2024-10-07 19:45:43', 2, 29.80, 12, 2, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (14, 1, '2024-10-07 20:37:11', 5, 98.10, 25, 0, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (20, 1, '2024-10-07 22:52:25', 3, 59.60, 25, 2, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (22, 9, '2024-10-11 00:07:04', 3, 13709.60, 7, 2, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (23, 9, '2024-10-11 00:10:05', 2, 5960.00, 4, 2, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (24, 9, '2024-10-11 00:14:48', 2, 5885.50, 4, 2, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (25, 9, '2024-10-11 00:21:07', 2, 5960.00, 4, 2, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (26, 9, '2024-10-11 00:23:07', 1, 983.40, 7, 2, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (27, 1, '2024-10-11 19:48:52', 2, 12819.00, 25, 2, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (28, 1, '2024-10-12 20:33:11', 5, 64.50, 25, 0, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (29, 1, '2024-10-12 20:41:06', 3, 193.50, 25, 2, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (30, 1, '2024-10-12 20:42:04', 5, 38.50, 25, 0, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (31, 1, '2024-10-14 20:32:23', 2, 35.70, 25, 0, '2025-03-30 00:30:48', NULL, '2025-03-30 00:39:02', NULL);
INSERT INTO `orders` VALUES (32, 1, '2024-10-15 19:22:49', 1, 59.60, 25, 0, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (33, 1, '2024-10-15 19:23:40', 3, 40.50, 25, 2, NULL, NULL, NULL, NULL);
INSERT INTO `orders` VALUES (34, 1, '2024-10-15 19:43:22', 1, 59.60, 25, 2, NULL, NULL, NULL, NULL);
INSERT INTO `orders` VALUES (35, 16, '2024-10-15 19:50:42', 1, 98.10, 12, 2, NULL, NULL, NULL, NULL);
INSERT INTO `orders` VALUES (36, 1, '2024-10-15 20:05:06', 2, 38.50, 25, 2, NULL, NULL, '2025-03-30 00:39:05', NULL);
INSERT INTO `orders` VALUES (37, 1, '2024-10-15 20:17:22', 1, 322.50, 25, 0, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (38, 1, '2025-03-04 18:38:09', 0, 24.80, 25, 2, NULL, NULL, NULL, NULL);
INSERT INTO `orders` VALUES (39, 1, '2025-03-04 19:49:50', 3, 129.00, 25, 1, NULL, NULL, NULL, NULL);
INSERT INTO `orders` VALUES (40, 1, '2025-03-14 22:21:07', 0, 29.80, 25, 1, NULL, NULL, NULL, NULL);
INSERT INTO `orders` VALUES (41, 1, '2025-03-15 21:43:19', 0, 153.90, 25, 2, NULL, NULL, NULL, NULL);
INSERT INTO `orders` VALUES (42, 1, '2025-03-15 21:47:51', 1, 107.10, 25, 2, NULL, NULL, NULL, NULL);
INSERT INTO `orders` VALUES (43, 1, '2025-03-21 13:39:30', 1, 29.80, 25, 1, NULL, NULL, NULL, NULL);
INSERT INTO `orders` VALUES (44, 1, '2025-03-21 13:42:56', 5, 77.00, 25, 2, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (45, 1, '2025-03-21 16:01:40', 1, 24.80, 25, 2, NULL, NULL, NULL, NULL);
INSERT INTO `orders` VALUES (46, 1, '2025-03-21 16:25:44', 5, 24.80, 25, 0, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (47, 2, '2025-03-21 22:40:38', 5, 108.80, 21, 2, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (48, 2, '2025-03-21 22:57:53', 5, 29.80, 21, 2, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (49, 2, '2025-03-21 23:00:01', 5, 13.50, 21, 2, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (50, 2, '2025-03-21 23:00:22', 1, 35.70, 21, 2, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (51, 24, '2025-03-27 13:11:27', 5, 77.00, 22, 2, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (52, 24, '2025-03-27 13:14:18', 5, 77.00, 22, 2, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (53, 24, '2025-03-27 13:40:40', 1, 68.30, 22, 2, NULL, NULL, NULL, NULL);
INSERT INTO `orders` VALUES (54, 24, '2025-03-27 14:25:40', 1, 93.10, 22, 2, NULL, NULL, NULL, NULL);
INSERT INTO `orders` VALUES (55, 24, '2025-03-27 14:28:17', 5, 93.10, 22, 2, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (56, 24, '2025-03-27 14:32:48', 1, 63.30, 22, 2, NULL, NULL, NULL, NULL);
INSERT INTO `orders` VALUES (57, 24, '2025-03-27 14:41:23', 5, 193.50, 22, 2, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (58, 24, '2025-03-27 14:43:54', 5, 193.50, 22, 2, '2025-03-30 00:30:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (59, 24, '2025-03-27 14:50:32', 3, 64.50, 22, 2, '2025-03-30 00:30:48', '2025-03-30 00:20:11', '2025-03-30 00:30:46', '2025-03-30 00:31:11');
INSERT INTO `orders` VALUES (60, 1, '2025-03-27 21:53:09', 1, 59.60, 25, 2, NULL, NULL, NULL, NULL);
INSERT INTO `orders` VALUES (61, 1, '2025-03-29 00:43:34', 5, 38.50, 25, 2, '2025-03-29 00:48:34', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (62, 1, '2025-03-29 00:55:00', 5, 29.80, 25, 2, '2025-03-29 01:00:00', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (63, 1, '2025-03-29 13:44:22', 1, 90.50, 25, 2, '2025-03-29 13:49:22', '2025-03-29 13:45:10', NULL, NULL);
INSERT INTO `orders` VALUES (64, 1, '2025-03-29 13:46:45', 5, 64.50, 25, 2, '2025-03-29 13:51:45', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (65, 1, '2025-03-29 20:58:05', 5, 103.00, 25, 2, '2025-03-29 21:03:06', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (66, 1, '2025-03-29 21:19:34', 5, 103.00, 25, 2, '2025-03-29 21:24:35', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (67, 1, '2025-03-29 22:52:21', 5, 103.00, 24, 2, '2025-03-29 22:57:22', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (68, 1, '2025-03-29 22:54:30', 2, 73.10, 24, 2, '2025-03-29 22:59:31', '2025-03-29 22:54:45', NULL, NULL);
INSERT INTO `orders` VALUES (69, 1, '2025-03-29 23:00:58', 5, 64.50, 25, 2, '2025-03-29 23:05:59', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (70, 1, '2025-03-29 23:01:08', 5, 38.50, 24, 2, '2025-03-29 23:06:09', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (71, 1, '2025-03-29 23:24:10', 5, 64.50, 25, 2, '2025-03-29 23:29:10', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (72, 1, '2025-03-29 23:27:37', 5, 38.50, 25, 2, '2025-03-29 23:28:37', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (73, 1, '2025-03-29 23:33:39', 5, 29.80, 25, 2, '2025-03-29 23:34:40', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (74, 1, '2025-03-29 23:36:21', 5, 29.80, 24, 2, '2025-03-29 23:37:22', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (75, 1, '2025-03-29 23:47:49', 5, 64.50, 25, 2, '2025-03-29 23:48:50', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (76, 1, '2025-03-29 23:54:49', 5, 64.50, 25, 2, '2025-03-29 23:55:50', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (77, 1, '2025-03-29 23:59:22', 5, 64.50, 25, 2, '2025-03-30 00:00:23', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (78, 1, '2025-03-30 00:02:18', 5, 38.50, 25, 2, '2025-03-30 00:03:19', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (79, 1, '2025-03-30 00:03:52', 5, 64.50, 25, 2, '2025-03-30 00:04:52', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (80, 1, '2025-03-30 00:03:58', 5, 38.50, 25, 2, '2025-03-30 00:04:58', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (81, 1, '2025-03-30 00:09:21', 5, 64.50, 24, 2, '2025-03-30 00:10:22', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (82, 1, '2025-03-30 00:09:28', 5, 38.50, 25, 2, '2025-03-30 00:10:28', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (83, 24, '2025-03-30 00:14:42', 5, 29.80, 22, 2, '2025-03-30 00:15:43', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (84, 24, '2025-03-30 00:15:05', 5, 38.50, 22, 2, '2025-03-30 00:16:06', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (85, 1, '2025-04-04 21:20:47', 5, 64.50, 25, 2, '2025-04-04 21:21:47', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (86, 1, '2025-04-04 22:07:49', 5, 64.50, 25, 2, '2025-04-04 22:08:50', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (87, 1, '2025-04-04 22:08:06', 5, 129.00, 25, 2, '2025-04-04 22:09:07', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (88, 1, '2025-04-04 22:08:40', 5, 129.00, 25, 2, '2025-04-04 22:09:40', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (89, 1, '2025-04-05 19:25:07', 5, 40.50, 24, 2, '2025-04-05 19:26:08', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (90, 1, '2025-04-06 17:09:31', 5, 1173.10, 25, 2, '2025-04-06 17:10:32', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (91, 1, '2025-04-06 17:13:02', 5, 1173.10, 25, 2, '2025-04-06 17:14:02', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (92, 1, '2025-04-06 17:13:48', 5, 1173.10, 24, 2, '2025-04-06 17:14:48', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (93, 1, '2025-04-06 19:07:49', 5, 43.30, 27, 2, '2025-04-06 19:08:50', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (94, 1, '2025-04-06 19:41:19', 5, 13.50, 28, 2, '2025-04-06 19:42:19', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (95, 1, '2025-04-06 19:42:55', 5, 13.50, 24, 0, '2025-04-06 19:43:56', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (96, 1, '2025-04-06 19:48:46', 5, 13.50, 25, 2, '2025-04-06 19:49:47', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (97, 1, '2025-04-06 19:48:53', 2, 29.80, 24, 2, '2025-04-06 19:49:53', '2025-04-06 19:49:02', '2025-04-19 19:13:20', NULL);
INSERT INTO `orders` VALUES (98, 1, '2025-04-06 20:14:03', 5, 13.50, 24, 2, '2025-04-06 20:15:04', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (99, 1, '2025-04-06 20:16:39', 5, 29.80, 25, 2, '2025-04-06 20:17:40', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (100, 23, '2025-04-06 20:44:15', 5, 43.30, 30, 2, '2025-04-06 20:45:15', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (101, 23, '2025-04-06 20:44:52', 3, 74.50, 30, 2, '2025-04-06 20:45:53', '2025-04-06 20:45:02', '2025-04-06 21:32:31', '2025-04-06 22:12:22');
INSERT INTO `orders` VALUES (102, 23, '2025-04-06 20:46:42', 5, 29.80, 29, 2, '2025-04-06 20:47:43', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (103, 25, '2025-04-07 13:34:02', 5, 29.80, 31, 2, '2025-04-07 13:35:03', NULL, NULL, NULL);
INSERT INTO `orders` VALUES (104, 1, '2025-04-17 23:05:45', 5, 29.80, 25, 2, '2025-04-17 23:06:45', NULL, NULL, NULL);

-- ----------------------------
-- Table structure for shoppingcart
-- ----------------------------
DROP TABLE IF EXISTS `shoppingcart`;
CREATE TABLE `shoppingcart`  (
  `cart_id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `medication_id` int NOT NULL,
  `quantity` int NOT NULL,
  `price` decimal(10, 2) NOT NULL,
  `total_price` decimal(10, 2) NULL DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`cart_id`) USING BTREE,
  UNIQUE INDEX `user_id`(`user_id` ASC, `medication_id` ASC) USING BTREE,
  INDEX `medication_id`(`medication_id` ASC) USING BTREE,
  CONSTRAINT `shoppingcart_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `shoppingcart_ibfk_2` FOREIGN KEY (`medication_id`) REFERENCES `medication` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 100 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of shoppingcart
-- ----------------------------
INSERT INTO `shoppingcart` VALUES (50, 16, 5, 5, 74.50, 372.50, '2024-10-14 20:55:45', '2025-04-06 16:58:55');
INSERT INTO `shoppingcart` VALUES (91, 1, 6, 1, 24.80, 24.80, '2025-04-06 17:24:36', '2025-04-06 17:24:36');
INSERT INTO `shoppingcart` VALUES (92, 1, 5, 1, 74.50, 74.50, '2025-04-06 17:24:41', '2025-04-06 17:24:41');
INSERT INTO `shoppingcart` VALUES (93, 1, 15, 2, 77.23, 154.46, '2025-04-06 17:24:45', '2025-04-06 17:24:45');
INSERT INTO `shoppingcart` VALUES (96, 23, 5, 1, 74.50, 74.50, '2025-04-06 20:43:51', '2025-04-06 20:43:51');
INSERT INTO `shoppingcart` VALUES (99, 1, 1, 1, 13.50, 13.50, '2025-04-07 17:36:16', '2025-04-07 17:36:16');
INSERT INTO `shoppingcart` VALUES (100, 1, 9, 1, 375.00, 375.00, '2025-04-19 13:47:24', '2025-04-19 13:47:24');

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `userno` varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '账号',
  `name` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '名字',
  `password` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '密码',
  `age` int NULL DEFAULT NULL,
  `sex` int NULL DEFAULT NULL COMMENT '性别, 0为女, 1为男',
  `phone` varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '电话号码',
  `role_id` int NULL DEFAULT NULL COMMENT '角色 0超级管理员，1管理员，2普通账号',
  `deleted` tinyint NULL DEFAULT NULL COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 30 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'adminsa', '仙风道骨', '$2a$10$GHKX4K.Xikbr5HBk8EMdZO44QFopwSoNsw7XKw3X1mybyIrgVt5aW', 24, 1, '13926309210', 0, 0);
INSERT INTO `user` VALUES (2, 'admin1', '管理员1', '	\r\n$2a$10$TztgIDZqPzYJnkPmyb8VGOmnHIT7H75ipGY6o1qqd7tbY7feOr8Sm', 23, 0, '13926309211', 1, 0);
INSERT INTO `user` VALUES (3, 'admin2', '管理员2', '	\r\n$2a$10$TztgIDZqPzYJnkPmyb8VGOmnHIT7H75ipGY6o1qqd7tbY7feOr8Sm', 20, 0, '13926309212', 1, 0);
INSERT INTO `user` VALUES (4, 'mvfvuo', '高秀英', '	\r\n$2a$10$TztgIDZqPzYJnkPmyb8VGOmnHIT7H75ipGY6o1qqd7tbY7feOr8Sm', 22, 0, '16123163813', 2, 0);
INSERT INTO `user` VALUES (5, 'vhsjro', '金致远', '	\r\n$2a$10$TztgIDZqPzYJnkPmyb8VGOmnHIT7H75ipGY6o1qqd7tbY7feOr8Sm', 35, 0, '18284922716', 2, 0);
INSERT INTO `user` VALUES (6, 'surecv', '王秀英', '	\r\n$2a$10$TztgIDZqPzYJnkPmyb8VGOmnHIT7H75ipGY6o1qqd7tbY7feOr8Sm', 30, 0, '16618585685', 2, 0);
INSERT INTO `user` VALUES (8, 'wniktt', '任晓明', '	\r\n$2a$10$TztgIDZqPzYJnkPmyb8VGOmnHIT7H75ipGY6o1qqd7tbY7feOr8Sm', 38, 1, '10697677971', 2, 0);
INSERT INTO `user` VALUES (9, 'yefanxiaoma', '富哥', '$2a$10$rPwghfCadAIAxPAFvhofB.mWo9o8azfI09DiIDQDGeAJ5okqzGdOu', 36, 1, '13926309213', 2, 0);
INSERT INTO `user` VALUES (11, 'abcdefg', '123', '	\r\n$2a$10$TztgIDZqPzYJnkPmyb8VGOmnHIT7H75ipGY6o1qqd7tbY7feOr8Sm', 40, 1, '13169391831', 2, 0);
INSERT INTO `user` VALUES (16, 'yefan', 'x', '	\r\n$2a$10$TztgIDZqPzYJnkPmyb8VGOmnHIT7H75ipGY6o1qqd7tbY7feOr8Sm', 20, 1, '13169391833', 2, 0);
INSERT INTO `user` VALUES (18, 'yefan1', '叶凡1', '	\r\n$2a$10$TztgIDZqPzYJnkPmyb8VGOmnHIT7H75ipGY6o1qqd7tbY7feOr8Sm', 22, 1, '13926309219', 1, 0);
INSERT INTO `user` VALUES (19, 'asdasd', '游客1', '	\r\n$2a$10$TztgIDZqPzYJnkPmyb8VGOmnHIT7H75ipGY6o1qqd7tbY7feOr8Sm', 69, 1, '13921109766', 2, 0);
INSERT INTO `user` VALUES (20, 'tianjiang', '天降之物', '	\r\n$2a$10$TztgIDZqPzYJnkPmyb8VGOmnHIT7H75ipGY6o1qqd7tbY7feOr8Sm', 30, 0, '13769391835', 2, 0);
INSERT INTO `user` VALUES (21, 'tt', '添加', '	\r\n$2a$10$TztgIDZqPzYJnkPmyb8VGOmnHIT7H75ipGY6o1qqd7tbY7feOr8Sm', 12, 0, '13969391835', 2, 0);
INSERT INTO `user` VALUES (22, 'xintianjia', '新添加', '	\r\n$2a$10$TztgIDZqPzYJnkPmyb8VGOmnHIT7H75ipGY6o1qqd7tbY7feOr8Sm', 21, 1, '13926309789', 2, 0);
INSERT INTO `user` VALUES (23, 'yefan66', 'yefan', '	\r\n$2a$10$TztgIDZqPzYJnkPmyb8VGOmnHIT7H75ipGY6o1qqd7tbY7feOr8Sm', 18, 1, '13723557233', 2, 0);
INSERT INTO `user` VALUES (24, 'wang123', NULL, '	\r\n$2a$10$TztgIDZqPzYJnkPmyb8VGOmnHIT7H75ipGY6o1qqd7tbY7feOr8Sm', NULL, NULL, NULL, 2, 0);
INSERT INTO `user` VALUES (25, 'kefu1', '客服1', '	\r\n$2a$10$TztgIDZqPzYJnkPmyb8VGOmnHIT7H75ipGY6o1qqd7tbY7feOr8Sm', 22, 1, '13926309218', 1, 0);
INSERT INTO `user` VALUES (28, 'wangjin', '王林', '$2a$10$Zck.svadafpbcGGLqHrWfeKqqyT2lZK9qFq/AcgiWUlA.C4.KyMvG', 18, 1, '13723557533', 2, 1);
INSERT INTO `user` VALUES (29, 'wang1', '王瑾', '$2a$10$iWyHE8GCN4lTNj30fHsJ1.vHgIpL4Kmy38trd4cwvE/VF3fU4ppvu', 18, 1, '13921109722', 1, 0);
INSERT INTO `user` VALUES (30, 'qweasd', NULL, '$2a$10$fB9JT3k1KKmjaCTukCDLluV2dSapoOq8tMcwYI0uTCfYyThokbhOK', NULL, NULL, NULL, 2, 1);

-- ----------------------------
-- Table structure for user_address
-- ----------------------------
DROP TABLE IF EXISTS `user_address`;
CREATE TABLE `user_address`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '收货人姓名',
  `mobile` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '手机号',
  `province` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '省份',
  `city` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '城市',
  `district` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '区县',
  `detail` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '详细地址',
  `user_id` int NOT NULL COMMENT '外键',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `isDefault` tinyint NULL DEFAULT NULL COMMENT '默认地址',
  `deleted` tinyint NOT NULL COMMENT '逻辑删除标记',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  CONSTRAINT `user_address_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_address
-- ----------------------------
INSERT INTO `user_address` VALUES (4, '帆帆', '13926309211', '浙江省', '嘉兴市', '嘉善县', '陆家嘴金融区滨江大道旁', 9, '2025-04-06 18:51:01', 0, 0);
INSERT INTO `user_address` VALUES (7, '帆帆', '13926309211', '广东省', '广州市', '越秀区', '广州塔261号', 9, '2025-04-06 18:51:02', 0, 0);
INSERT INTO `user_address` VALUES (12, '王', '13926309213', '广东省', '广州市', '越秀区', '广州塔261号', 16, '2025-04-06 18:51:02', 1, 0);
INSERT INTO `user_address` VALUES (14, 'XX', '13569391835', '北京市', '市辖区', '东城区', '东城区附近', 16, '2025-04-06 18:51:03', 0, 0);
INSERT INTO `user_address` VALUES (21, '小红', '15975392340', '山西省', '阳泉市', '矿区', '广东药科大学云浮校区', 2, '2025-04-06 18:51:04', 0, 0);
INSERT INTO `user_address` VALUES (22, 'wang', '13555555555', '内蒙古自治区', '赤峰市', '松山区', '垌心街13号', 24, '2025-04-06 18:51:04', 0, 0);
INSERT INTO `user_address` VALUES (24, 'qwe', '16875555555', '江苏省', '常州市', '新北区', '798酒馆', 1, '2025-04-06 19:14:22', 1, 0);
INSERT INTO `user_address` VALUES (25, '仙风道骨', '13926390210', '广东省', '广州市', '海珠区', '广州塔', 1, '2025-04-06 18:51:05', 0, 0);
INSERT INTO `user_address` VALUES (26, '夜小黑', '13926309210', '广东省', '广州市', '天河区', '珠江新城', 1, '2025-04-06 19:03:22', 0, 1);
INSERT INTO `user_address` VALUES (27, '测试1', '13926309210', '北京市', '市辖区', '通州区', '中南海', 1, '2025-04-06 19:13:44', 0, 1);
INSERT INTO `user_address` VALUES (28, '测试666', '13926309210', '山西省', '晋城市', '陵川县', '啊大苏打大', 1, '2025-04-06 19:41:33', 0, 1);
INSERT INTO `user_address` VALUES (29, '叶凡', '17366666666', '安徽省', '蚌埠市', '禹会区', '蚌埠猪了', 23, '2025-04-06 20:43:07', 1, 0);
INSERT INTO `user_address` VALUES (30, '叶7', '19463675121', '安徽省', '蚌埠市', '龙子湖区', '去维权中心城镇新增', 23, '2025-04-06 20:46:18', 0, 1);
INSERT INTO `user_address` VALUES (31, '入侵1', '13723557566', '山西省', '长治市', '屯留区', '嘿嘿嘿嘿嘿嘿嘿', 25, '2025-04-07 14:36:35', 0, 1);

SET FOREIGN_KEY_CHECKS = 1;
