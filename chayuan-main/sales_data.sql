/*
 Navicat Premium Dump SQL

 Source Server         : yolo
 Source Server Type    : MySQL
 Source Server Version : 90200 (9.2.0)
 Source Host           : localhost:3306
 Source Schema         : yolodatabase

 Target Server Type    : MySQL
 Target Server Version : 90200 (9.2.0)
 File Encoding         : 65001

 Date: 01/09/2025 13:39:09
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for sales_data
-- ----------------------------
DROP TABLE IF EXISTS `sales_data`;
CREATE TABLE `sales_data`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `category` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '销售类别',
  `product_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '产品名称',
  `sales_amount` decimal(15, 2) NOT NULL COMMENT '销售金额',
  `sales_quantity` decimal(10, 2) NOT NULL COMMENT '销售数量',
  `channel` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '销售渠道',
  `region` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '销售地区',
  `sale_date` date NOT NULL COMMENT '销售日期',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_category`(`category` ASC) USING BTREE,
  INDEX `idx_sale_date`(`sale_date` ASC) USING BTREE,
  INDEX `idx_channel`(`channel` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 52 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '销售数据表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sales_data
-- ----------------------------
INSERT INTO `sales_data` VALUES (1, 'tea-sales-quarterly', '西湖龙井', 702000.00, 4680.00, '综合渠道', '浙江省', '2024-09-30', '2025-08-30 22:36:40', '2025-08-30 22:36:40');
INSERT INTO `sales_data` VALUES (2, 'tea-sales-quarterly', '碧螺春', 455000.00, 3250.00, '综合渠道', '江苏省', '2024-09-30', '2025-08-30 22:36:40', '2025-08-30 22:36:40');
INSERT INTO `sales_data` VALUES (3, 'tea-sales-quarterly', '铁观音', 376700.00, 2890.00, '综合渠道', '福建省', '2024-09-30', '2025-08-30 22:36:40', '2025-08-30 22:36:40');
INSERT INTO `sales_data` VALUES (4, 'tea-sales-yearly', '西湖龙井', 2808000.00, 18720.00, '综合渠道', '全国', '2024-12-31', '2025-08-30 22:36:41', '2025-08-30 22:36:41');
INSERT INTO `sales_data` VALUES (5, 'tea-sales-yearly', '碧螺春', 1820000.00, 13000.00, '综合渠道', '全国', '2024-12-31', '2025-08-30 22:36:41', '2025-08-30 22:36:41');
INSERT INTO `sales_data` VALUES (6, 'tea-sales-yearly', '铁观音', 1506800.00, 11560.00, '综合渠道', '全国', '2024-12-31', '2025-08-30 22:36:41', '2025-08-30 22:36:41');
INSERT INTO `sales_data` VALUES (7, 'tea-sales-daily', '西湖龙井', 7800.00, 52.00, '天猫旗舰店', '浙江省杭州市', '2024-12-15', '2025-08-30 22:36:41', '2025-08-30 22:36:41');
INSERT INTO `sales_data` VALUES (8, 'tea-sales-daily', '碧螺春', 5040.00, 36.00, '京东旗舰店', '江苏省苏州市', '2024-12-15', '2025-08-30 22:36:41', '2025-08-30 22:36:41');
INSERT INTO `sales_data` VALUES (9, 'tea-sales-daily', '黄山毛峰', 3360.00, 28.00, '线下专卖店', '安徽省黄山市', '2024-12-15', '2025-08-30 22:36:41', '2025-08-30 22:36:41');
INSERT INTO `sales_data` VALUES (10, 'tea-sales-customer', 'VIP客户', 255000.00, 850.00, '会员专享', '全国', '2024-12-01', '2025-08-30 22:36:42', '2025-08-30 22:36:42');
INSERT INTO `sales_data` VALUES (11, 'tea-sales-customer', '普通客户', 384000.00, 3200.00, '标准渠道', '全国', '2024-12-01', '2025-08-30 22:36:42', '2025-08-30 22:36:42');
INSERT INTO `sales_data` VALUES (12, 'tea-sales-customer', '企业客户', 180000.00, 1200.00, '企业采购', '全国', '2024-12-01', '2025-08-30 22:36:42', '2025-08-30 22:36:42');
INSERT INTO `sales_data` VALUES (13, 'tea-revenue-analysis', '高端产品线', 360000.00, 1200.00, '精品店', '一线城市', '2024-12-01', '2025-08-30 22:36:42', '2025-08-30 22:36:42');
INSERT INTO `sales_data` VALUES (14, 'tea-revenue-analysis', '中端产品线', 456000.00, 3800.00, '商超渠道', '二线城市', '2024-12-01', '2025-08-30 22:36:42', '2025-08-30 22:36:42');
INSERT INTO `sales_data` VALUES (15, 'tea-revenue-analysis', '经济产品线', 312000.00, 5200.00, '电商平台', '三四线城市', '2024-12-01', '2025-08-30 22:36:42', '2025-08-30 22:36:42');
INSERT INTO `sales_data` VALUES (16, 'tea-market-share', '西湖龙井', 675000.00, 4500.00, '全渠道', '绿茶市场', '2024-12-01', '2025-08-30 22:36:43', '2025-08-30 22:36:43');
INSERT INTO `sales_data` VALUES (17, 'tea-market-share', '铁观音', 416000.00, 3200.00, '全渠道', '乌龙茶市场', '2024-12-01', '2025-08-30 22:36:43', '2025-08-30 22:36:43');
INSERT INTO `sales_data` VALUES (18, 'tea-market-share', '普洱茶', 420000.00, 2800.00, '全渠道', '黑茶市场', '2024-12-01', '2025-08-30 22:36:43', '2025-08-30 22:36:43');
INSERT INTO `sales_data` VALUES (19, 'tea-sales-forecast', '西湖龙井预测', 780000.00, 5200.00, '综合预测', '浙江省', '2025-01-31', '2025-08-30 22:36:43', '2025-08-30 22:36:43');
INSERT INTO `sales_data` VALUES (20, 'tea-sales-forecast', '碧螺春预测', 504000.00, 3600.00, '综合预测', '江苏省', '2025-01-31', '2025-08-30 22:36:43', '2025-08-30 22:36:43');
INSERT INTO `sales_data` VALUES (21, 'tea-sales-forecast', '铁观音预测', 403000.00, 3100.00, '综合预测', '福建省', '2025-01-31', '2025-08-30 22:36:43', '2025-08-30 22:36:43');
INSERT INTO `sales_data` VALUES (22, 'tea-sales-product', '西湖龙井(经典)', 147000.00, 980.00, '全渠道', '全国', '2024-12-01', '2025-08-30 22:37:03', '2025-08-30 22:37:03');
INSERT INTO `sales_data` VALUES (23, 'tea-sales-product', '碧螺春(春茶)', 106400.00, 760.00, '全渠道', '全国', '2024-12-01', '2025-08-30 22:37:03', '2025-08-30 22:37:03');
INSERT INTO `sales_data` VALUES (24, 'tea-sales-product', '铁观音(清香)', 80600.00, 620.00, '全渠道', '全国', '2024-12-01', '2025-08-30 22:37:03', '2025-08-30 22:37:03');
INSERT INTO `sales_data` VALUES (25, 'tea-sales-region', '综合', 480000.00, 3200.00, '全渠道', '华东', '2024-12-01', '2025-08-30 22:37:03', '2025-08-30 22:37:03');
INSERT INTO `sales_data` VALUES (26, 'tea-sales-region', '综合', 399000.00, 2850.00, '全渠道', '华南', '2024-12-01', '2025-08-30 22:37:03', '2025-08-30 22:37:03');
INSERT INTO `sales_data` VALUES (27, 'tea-sales-region', '综合', 273000.00, 2100.00, '全渠道', '华北', '2024-12-01', '2025-08-30 22:37:04', '2025-08-30 22:37:04');
INSERT INTO `sales_data` VALUES (28, 'tea-sales-region', '综合', 240500.00, 1850.00, '全渠道', '华中', '2024-12-01', '2025-08-30 22:37:04', '2025-08-30 22:37:04');
INSERT INTO `sales_data` VALUES (29, 'tea-sales-region', '综合', 214500.00, 1650.00, '全渠道', '西南', '2024-12-01', '2025-08-30 22:37:04', '2025-08-30 22:37:04');
INSERT INTO `sales_data` VALUES (30, 'tea-sales-region', '综合', 184600.00, 1420.00, '全渠道', '西北', '2024-12-01', '2025-08-30 22:37:04', '2025-08-30 22:37:04');
INSERT INTO `sales_data` VALUES (31, 'tea-sales-region', '综合', 166400.00, 1280.00, '全渠道', '东北', '2024-12-01', '2025-08-30 22:37:04', '2025-08-30 22:37:04');
INSERT INTO `sales_data` VALUES (32, 'tea-sales-trend', '西湖龙井趋势', 123000.00, 820.00, '综合', '全国', '2024-08-01', '2025-08-30 22:37:04', '2025-08-30 22:37:04');
INSERT INTO `sales_data` VALUES (33, 'tea-sales-trend', '西湖龙井趋势', 133500.00, 890.00, '综合', '全国', '2024-09-01', '2025-08-30 22:37:04', '2025-08-30 22:37:04');
INSERT INTO `sales_data` VALUES (34, 'tea-sales-trend', '西湖龙井趋势', 144000.00, 960.00, '综合', '全国', '2024-10-01', '2025-08-30 22:37:05', '2025-08-30 22:37:05');
INSERT INTO `sales_data` VALUES (35, 'tea-sales-trend', '西湖龙井趋势', 153000.00, 1020.00, '综合', '全国', '2024-11-01', '2025-08-30 22:37:05', '2025-08-30 22:37:05');
INSERT INTO `sales_data` VALUES (36, 'tea-sales-trend', '西湖龙井趋势', 162000.00, 1080.00, '综合', '全国', '2024-12-01', '2025-08-30 22:37:05', '2025-08-30 22:37:05');
INSERT INTO `sales_data` VALUES (37, 'tea-sales-product', '西湖龙井(经典)', 147000.00, 980.00, '全渠道', '全国', '2024-12-01', '2025-08-30 22:37:15', '2025-08-30 22:37:15');
INSERT INTO `sales_data` VALUES (38, 'tea-sales-product', '碧螺春(春茶)', 106400.00, 760.00, '全渠道', '全国', '2024-12-01', '2025-08-30 22:37:15', '2025-08-30 22:37:15');
INSERT INTO `sales_data` VALUES (39, 'tea-sales-product', '铁观音(清香)', 80600.00, 620.00, '全渠道', '全国', '2024-12-01', '2025-08-30 22:37:16', '2025-08-30 22:37:16');
INSERT INTO `sales_data` VALUES (40, 'tea-sales-region', '综合', 480000.00, 3200.00, '全渠道', '华东', '2024-12-01', '2025-08-30 22:37:16', '2025-08-30 22:37:16');
INSERT INTO `sales_data` VALUES (41, 'tea-sales-region', '综合', 399000.00, 2850.00, '全渠道', '华南', '2024-12-01', '2025-08-30 22:37:16', '2025-08-30 22:37:16');
INSERT INTO `sales_data` VALUES (42, 'tea-sales-region', '综合', 273000.00, 2100.00, '全渠道', '华北', '2024-12-01', '2025-08-30 22:37:16', '2025-08-30 22:37:16');
INSERT INTO `sales_data` VALUES (43, 'tea-sales-region', '综合', 240500.00, 1850.00, '全渠道', '华中', '2024-12-01', '2025-08-30 22:37:16', '2025-08-30 22:37:16');
INSERT INTO `sales_data` VALUES (44, 'tea-sales-region', '综合', 214500.00, 1650.00, '全渠道', '西南', '2024-12-01', '2025-08-30 22:37:16', '2025-08-30 22:37:16');
INSERT INTO `sales_data` VALUES (45, 'tea-sales-region', '综合', 184600.00, 1420.00, '全渠道', '西北', '2024-12-01', '2025-08-30 22:37:17', '2025-08-30 22:37:17');
INSERT INTO `sales_data` VALUES (46, 'tea-sales-region', '综合', 166400.00, 1280.00, '全渠道', '东北', '2024-12-01', '2025-08-30 22:37:17', '2025-08-30 22:37:17');
INSERT INTO `sales_data` VALUES (47, 'tea-sales-trend', '西湖龙井趋势', 123000.00, 820.00, '综合', '全国', '2024-08-01', '2025-08-30 22:37:17', '2025-08-30 22:37:17');
INSERT INTO `sales_data` VALUES (48, 'tea-sales-trend', '西湖龙井趋势', 133500.00, 890.00, '综合', '全国', '2024-09-01', '2025-08-30 22:37:17', '2025-08-30 22:37:17');
INSERT INTO `sales_data` VALUES (49, 'tea-sales-trend', '西湖龙井趋势', 144000.00, 960.00, '综合', '全国', '2024-10-01', '2025-08-30 22:37:17', '2025-08-30 22:37:17');
INSERT INTO `sales_data` VALUES (50, 'tea-sales-trend', '西湖龙井趋势', 153000.00, 1020.00, '综合', '全国', '2024-11-01', '2025-08-30 22:37:17', '2025-08-30 22:37:17');
INSERT INTO `sales_data` VALUES (51, 'tea-sales-trend', '西湖龙井趋势', 162000.00, 1080.00, '综合', '全国', '2024-12-01', '2025-08-30 22:37:18', '2025-08-30 22:37:18');

-- 渠道销售矩阵数据 (tea-sales-channel)
INSERT INTO `sales_data` VALUES (52, 'tea-sales-channel', '淘宝销量', 45600.00, 285.00, '淘宝', '全国', '2024-12-01', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (53, 'tea-sales-channel', '京东销量', 33600.00, 210.00, '京东', '全国', '2024-12-01', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (54, 'tea-sales-channel', '拼多多销量', 22200.00, 185.00, '拼多多', '全国', '2024-12-01', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (55, 'tea-sales-channel', '小红书销量', 21600.00, 120.00, '小红书', '全国', '2024-12-01', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (56, 'tea-sales-channel', '抖音销量', 24750.00, 165.00, '抖音', '全国', '2024-12-01', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (57, 'tea-sales-channel', '线下门店销量', 19000.00, 95.00, '线下门店', '全国', '2024-12-01', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (58, 'tea-sales-channel', '微信小程序销量', 18500.00, 105.00, '微信小程序', '全国', '2024-12-01', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (59, 'tea-sales-channel', '快手销量', 16800.00, 112.00, '快手', '全国', '2024-12-01', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (60, 'tea-sales-channel', 'B站销量', 14200.00, 71.00, 'B站', '全国', '2024-12-01', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (61, 'tea-sales-channel', '天猫销量', 29800.00, 186.00, '天猫', '全国', '2024-12-01', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (62, 'tea-sales-channel', '唯品会销量', 12500.00, 83.00, '唯品会', '全国', '2024-12-01', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (63, 'tea-sales-channel', '苏宁易购销量', 15600.00, 97.00, '苏宁易购', '全国', '2024-12-01', '2025-08-30 22:43:00', '2025-08-30 22:43:00');

-- 用户评价分析数据 - 星级评价统计
INSERT INTO `sales_data` VALUES (64, 'tea-reviews-stars', '客户评价统计', 0.00, 2701.00, '综合平台', '全国', '2024-12-15', '2025-08-30 22:43:00', '2025-08-30 22:43:00');

-- 用户评价分析数据 - 差评关键词
INSERT INTO `sales_data` VALUES (65, 'tea-reviews-keywords', '物流太慢', 0.00, 156.00, '综合平台', '全国', '2024-12-15', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (66, 'tea-reviews-keywords', '包装简陋', 0.00, 128.00, '综合平台', '全国', '2024-12-15', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (67, 'tea-reviews-keywords', '价格偏高', 0.00, 98.00, '综合平台', '全国', '2024-12-15', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (68, 'tea-reviews-keywords', '口感一般', 0.00, 85.00, '综合平台', '全国', '2024-12-15', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (69, 'tea-reviews-keywords', '茶叶碎末多', 0.00, 72.00, '综合平台', '全国', '2024-12-15', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (70, 'tea-reviews-keywords', '服务态度差', 0.00, 63.00, '综合平台', '全国', '2024-12-15', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (71, 'tea-reviews-keywords', '香气不足', 0.00, 58.00, '综合平台', '全国', '2024-12-15', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (72, 'tea-reviews-keywords', '性价比低', 0.00, 45.00, '综合平台', '全国', '2024-12-15', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (73, 'tea-reviews-keywords', '包装破损', 0.00, 42.00, '综合平台', '全国', '2024-12-15', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (74, 'tea-reviews-keywords', '茶叶变质', 0.00, 38.00, '综合平台', '全国', '2024-12-15', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (75, 'tea-reviews-keywords', '发货慢', 0.00, 35.00, '综合平台', '全国', '2024-12-15', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (76, 'tea-reviews-keywords', '客服回复慢', 0.00, 32.00, '综合平台', '全国', '2024-12-15', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (77, 'tea-reviews-keywords', '茶汤苦涩', 0.00, 28.00, '综合平台', '全国', '2024-12-15', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (78, 'tea-reviews-keywords', '分量不足', 0.00, 25.00, '综合平台', '全国', '2024-12-15', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (79, 'tea-reviews-keywords', '保质期短', 0.00, 22.00, '综合平台', '全国', '2024-12-15', '2025-08-30 22:43:00', '2025-08-30 22:43:00');

-- 销售核心指标数据 (tea-sales-monthly) - 12月数据
INSERT INTO `sales_data` VALUES (80, 'tea-sales-monthly', '销售金额', 1800000.00, 12000.00, '综合', '全国', '2024-12-01', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (81, 'tea-sales-monthly', '销售单量', 0.00, 12000.00, '综合', '全国', '2024-12-01', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (82, 'tea-sales-monthly', '浏览人数', 0.00, 125000.00, '综合', '全国', '2024-12-01', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (83, 'tea-sales-monthly', '点击人数', 0.00, 45000.00, '综合', '全国', '2024-12-01', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (84, 'tea-sales-monthly', '点击率', 0.00, 36.00, '综合', '全国', '2024-12-01', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (85, 'tea-sales-monthly', '转化率', 0.00, 27.00, '综合', '全国', '2024-12-01', '2025-08-30 22:43:00', '2025-08-30 22:43:00');

-- 销售核心指标数据 (tea-sales-monthly) - 11月数据
INSERT INTO `sales_data` VALUES (86, 'tea-sales-monthly', '销售金额', 2000000.00, 13333.00, '综合', '全国', '2024-11-01', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (87, 'tea-sales-monthly', '销售单量', 0.00, 13333.00, '综合', '全国', '2024-11-01', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (88, 'tea-sales-monthly', '浏览人数', 0.00, 118000.00, '综合', '全国', '2024-11-01', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (89, 'tea-sales-monthly', '点击人数', 0.00, 42000.00, '综合', '全国', '2024-11-01', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (90, 'tea-sales-monthly', '点击率', 0.00, 36.00, '综合', '全国', '2024-11-01', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (91, 'tea-sales-monthly', '转化率', 0.00, 32.00, '综合', '全国', '2024-11-01', '2025-08-30 22:43:00', '2025-08-30 22:43:00');

-- 热门话题增量数据 (tea-hot-topics)
INSERT INTO `sales_data` VALUES (92, 'tea-hot-topics', '龙井茶春茶新品上市引热议', 1850.50, 12.80, '微博', '全网', '2024-12-15', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (93, 'tea-hot-topics', '明前茶品质对比测评', 1320.30, 8.50, '知乎', '全网', '2024-12-15', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (94, 'tea-hot-topics', '茶艺师推荐好茶榜单', 2150.20, 15.20, '抖音', '全网', '2024-12-15', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (95, 'tea-hot-topics', '冬季养生茶饮搭配', 980.60, 6.30, '小红书', '全网', '2024-12-15', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (96, 'tea-hot-topics', '茶叶收藏投资价值分析', 756.30, -2.10, '淘宝', '全网', '2024-12-15', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (97, 'tea-hot-topics', '有机茶园生态种植', 642.80, 4.70, '百度', '全网', '2024-12-15', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (98, 'tea-hot-topics', '茶文化传承与创新', 1280.40, 9.60, '微博', '全网', '2024-12-14', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (99, 'tea-hot-topics', '龙井茶制作工艺揭秘', 1450.70, 11.30, '知乎', '全网', '2024-12-14', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (100, 'tea-hot-topics', '茶叶保存技巧大全', 890.20, 7.80, '小红书', '全网', '2024-12-14', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (101, 'tea-hot-topics', '品茶入门指南', 1120.50, 5.90, '抖音', '全网', '2024-12-14', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (102, 'tea-hot-topics', '茶叶电商直播带货', 1680.90, 13.40, '淘宝', '全网', '2024-12-13', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (103, 'tea-hot-topics', '茶园旅游体验分享', 720.30, 3.20, '百度', '全网', '2024-12-13', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (104, 'tea-hot-topics', '茶叶包装设计创新', 950.80, 8.70, '微博', '全网', '2024-12-13', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (105, 'tea-hot-topics', '健康饮茶科学指导', 1350.60, 10.50, '知乎', '全网', '2024-12-12', '2025-08-30 22:43:00', '2025-08-30 22:43:00');
INSERT INTO `sales_data` VALUES (106, 'tea-hot-topics', '茶叶品牌营销策略', 1180.40, 6.80, '抖音', '全网', '2024-12-12', '2025-08-30 22:43:00', '2025-08-30 22:43:00');

SET FOREIGN_KEY_CHECKS = 1;
