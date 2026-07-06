package com.chayuan.backend.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

//@Component  // 注释掉以禁用启动时自动数据初始化
@RequiredArgsConstructor
public class DatabaseInitializer implements CommandLineRunner {

    private final JdbcTemplate jdbc;

    @Override
    public void run(String... args) throws Exception {
        String createTablesSQL = "\n" +
                "    CREATE TABLE IF NOT EXISTS `user`  (\n" +
                "      `id` int NOT NULL AUTO_INCREMENT,\n" +
                "      `username` varchar(255) NULL DEFAULT NULL,\n" +
                "      `password` varchar(255) NULL DEFAULT NULL,\n" +
                "      `email` varchar(255) NULL DEFAULT NULL,\n" +
                "      `phone` varchar(255) NULL DEFAULT NULL,\n" +
                "      `is_super` int NULL DEFAULT NULL,\n" +
                "      PRIMARY KEY (`id`) USING BTREE\n" +
                "    ) ENGINE = InnoDB;\n\n" +
                "    CREATE TABLE IF NOT EXISTS `camerarecords`  (\n" +
                "      `id` int NOT NULL AUTO_INCREMENT,\n" +
                "      `weight` varchar(255) NULL DEFAULT NULL,\n" +
                "      `conf` varchar(255) NULL DEFAULT NULL,\n" +
                "      `username` varchar(255) NULL DEFAULT NULL,\n" +
                "      `start_time` varchar(255) NULL DEFAULT NULL,\n" +
                "      `out_video` varchar(255) NULL DEFAULT NULL,\n" +
                "      `kind` varchar(255) NULL DEFAULT NULL,\n" +
                "      PRIMARY KEY (`id`) USING BTREE\n" +
                "    ) ENGINE = InnoDB;\n\n" +
                "    CREATE TABLE IF NOT EXISTS `imgrecords`  (\n" +
                "      `id` int NOT NULL AUTO_INCREMENT,\n" +
                "      `input_img` varchar(255) NULL DEFAULT NULL,\n" +
                "      `out_img` varchar(255) NULL DEFAULT NULL,\n" +
                "      `confidence` text NULL,\n" +
                "      `all_time` varchar(255) NULL DEFAULT NULL,\n" +
                "      `conf` decimal(5, 2) NULL DEFAULT NULL,\n" +
                "      `weight` varchar(255) NULL DEFAULT NULL,\n" +
                "      `username` varchar(255) NULL DEFAULT NULL,\n" +
                "      `start_time` varchar(255) NULL DEFAULT NULL,\n" +
                "      `label` text NULL,\n" +
                "      `ai` varchar(255) NULL DEFAULT NULL,\n" +
                "      `suggestion` longtext NULL,\n" +
                "      PRIMARY KEY (`id`) USING BTREE\n" +
                "    ) ENGINE = InnoDB;\n\n" +
                "    CREATE TABLE IF NOT EXISTS `leafgraderecords`  (\n" +
                "      `id` int NOT NULL AUTO_INCREMENT,\n" +
                "      `input_img` varchar(255) NULL DEFAULT NULL,\n" +
                "      `out_img` varchar(255) NULL DEFAULT NULL,\n" +
                "      `confidence` text NULL,\n" +
                "      `all_time` varchar(255) NULL DEFAULT NULL,\n" +
                "      `conf` decimal(5, 2) NULL DEFAULT NULL,\n" +
                "      `weight` varchar(255) NULL DEFAULT NULL,\n" +
                "      `username` varchar(255) NULL DEFAULT NULL,\n" +
                "      `start_time` varchar(255) NULL DEFAULT NULL,\n" +
                "      `label` text NULL,\n" +
                "      `ai` varchar(255) NULL DEFAULT NULL,\n" +
                "      `suggestion` longtext NULL,\n" +
                "      PRIMARY KEY (`id`) USING BTREE\n" +
                "    ) ENGINE = InnoDB;\n\n" +
                "    CREATE TABLE IF NOT EXISTS `videorecords`  (\n" +
                "      `id` int NOT NULL AUTO_INCREMENT,\n" +
                "      `input_video` varchar(255) NULL DEFAULT NULL,\n" +
                "      `out_video` varchar(255) NULL DEFAULT NULL,\n" +
                "      `confidence` text NULL,\n" +
                "      `all_time` varchar(255) NULL DEFAULT NULL,\n" +
                "      `conf` decimal(5, 2) NULL DEFAULT NULL,\n" +
                "      `weight` varchar(255) NULL DEFAULT NULL,\n" +
                "      `username` varchar(255) NULL DEFAULT NULL,\n" +
                "      `start_time` varchar(255) NULL DEFAULT NULL,\n" +
                "      `label` varchar(255) NULL DEFAULT NULL,\n" +
                "      PRIMARY KEY (`id`) USING BTREE\n" +
                "    ) ENGINE = InnoDB;\n\n" +
                "    CREATE TABLE IF NOT EXISTS `detection_tasks` (\n" +
                "      `id` int NOT NULL AUTO_INCREMENT,\n" +
                "      `name` varchar(255) NOT NULL,\n" +
                "      `area` varchar(255) NOT NULL,\n" +
                "      `type` varchar(255) NOT NULL,\n" +
                "      `assignedUser` varchar(255) NOT NULL,\n" +
                "      `createdAt` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,\n" +
                "      `is_read` tinyint(1) NOT NULL DEFAULT 0,\n" +
                "      PRIMARY KEY (`id`)\n" +
                "    ) ENGINE = InnoDB;\n\n" +
                
                "    CREATE TABLE IF NOT EXISTS `home_data` (\n" +
                "      `id` int NOT NULL AUTO_INCREMENT,\n" +
                "      `category` varchar(100) NOT NULL COMMENT '数据类别',\n" +
                "      `name` varchar(255) NOT NULL COMMENT '数据名称',\n" +
                "      `value` varchar(255) NOT NULL COMMENT '数据值',\n" +
                "      `unit` varchar(50) DEFAULT NULL COMMENT '单位',\n" +
                "      `type` varchar(50) DEFAULT 'number' COMMENT '数据类型',\n" +
                "      `sentiment` varchar(50) DEFAULT NULL COMMENT '情感倾向',\n" +
                "      `source` varchar(100) DEFAULT NULL COMMENT '数据来源',\n" +
                "      `trend` varchar(50) DEFAULT NULL COMMENT '趋势',\n" +
                "      `platform` varchar(100) DEFAULT NULL COMMENT '平台',\n" +
                "      `unitPrice` decimal(10,2) DEFAULT NULL COMMENT '单价',\n" +
                "      `sales` decimal(15,2) DEFAULT NULL COMMENT '销售额',\n" +
                "      `repurchaseRate` decimal(5,2) DEFAULT NULL COMMENT '复购率',\n" +
                "      `created_at` timestamp DEFAULT CURRENT_TIMESTAMP,\n" +
                "      `updated_at` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,\n" +
                "      PRIMARY KEY (`id`),\n" +
                "      INDEX `idx_category` (`category`)\n" +
                "    ) ENGINE = InnoDB COMMENT='首页数据表';\n\n" +
                
                "    CREATE TABLE IF NOT EXISTS `monitor_data` (\n" +
                "      `id` int NOT NULL AUTO_INCREMENT,\n" +
                "      `category` varchar(100) NOT NULL COMMENT '监控类别',\n" +
                "      `parameter_name` varchar(255) NOT NULL COMMENT '参数名称',\n" +
                "      `parameter_value` varchar(255) NOT NULL COMMENT '参数值',\n" +
                "      `unit` varchar(50) DEFAULT NULL COMMENT '单位',\n" +
                "      `location` varchar(255) DEFAULT NULL COMMENT '位置',\n" +
                "      `status` varchar(50) DEFAULT 'normal' COMMENT '状态',\n" +
                "      `created_at` timestamp DEFAULT CURRENT_TIMESTAMP,\n" +
                "      `updated_at` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,\n" +
                "      PRIMARY KEY (`id`),\n" +
                "      INDEX `idx_category` (`category`),\n" +
                "      INDEX `idx_location` (`location`)\n" +
                "    ) ENGINE = InnoDB COMMENT='监控数据表';\n\n" +
                
                "    CREATE TABLE IF NOT EXISTS `sales_data` (\n" +
                "      `id` int NOT NULL AUTO_INCREMENT,\n" +
                "      `category` varchar(100) NOT NULL COMMENT '销售类别',\n" +
                "      `product_name` varchar(255) NOT NULL COMMENT '产品名称',\n" +
                "      `sales_amount` decimal(15,2) NOT NULL COMMENT '销售金额',\n" +
                "      `sales_quantity` decimal(10,2) NOT NULL COMMENT '销售数量',\n" +
                "      `channel` varchar(100) DEFAULT NULL COMMENT '销售渠道',\n" +
                "      `region` varchar(100) DEFAULT NULL COMMENT '销售地区',\n" +
                "      `sale_date` date NOT NULL COMMENT '销售日期',\n" +
                "      `created_at` timestamp DEFAULT CURRENT_TIMESTAMP,\n" +
                "      `updated_at` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,\n" +
                "      PRIMARY KEY (`id`),\n" +
                "      INDEX `idx_category` (`category`),\n" +
                "      INDEX `idx_sale_date` (`sale_date`),\n" +
                "      INDEX `idx_channel` (`channel`)\n" +
                "    ) ENGINE = InnoDB COMMENT='销售数据表';\n\n" +
                
                "    CREATE TABLE IF NOT EXISTS `production_data` (\n" +
                "      `id` int NOT NULL AUTO_INCREMENT,\n" +
                "      `category` varchar(100) NOT NULL COMMENT '生产类别',\n" +
                "      `process_step` varchar(100) NOT NULL COMMENT '工艺步骤',\n" +
                "      `parameter_name` varchar(255) NOT NULL COMMENT '参数名称',\n" +
                "      `parameter_value` varchar(255) NOT NULL COMMENT '参数值',\n" +
                "      `unit` varchar(50) DEFAULT NULL COMMENT '单位',\n" +
                "      `worker_name` varchar(100) DEFAULT NULL COMMENT '工人姓名',\n" +
                "      `batch_number` varchar(100) DEFAULT NULL COMMENT '批次号',\n" +
                "      `production_date` date NOT NULL COMMENT '生产日期',\n" +
                "      `created_at` timestamp DEFAULT CURRENT_TIMESTAMP,\n" +
                "      `updated_at` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,\n" +
                "      PRIMARY KEY (`id`),\n" +
                "      INDEX `idx_category` (`category`),\n" +
                "      INDEX `idx_process_step` (`process_step`),\n" +
                "      INDEX `idx_production_date` (`production_date`)\n" +
                "    ) ENGINE = InnoDB COMMENT='生产数据表';\n";
        jdbc.execute(createTablesSQL);

        Integer userCount = jdbc.queryForObject("SELECT COUNT(*) FROM `user`", Integer.class);
        if (userCount != null && userCount == 0) {
            jdbc.execute("INSERT INTO `user` VALUES (1, 'admin', '123456', NULL, NULL, 1);");
            jdbc.execute("INSERT INTO `user` VALUES (7, '1111', '1111', '2925901323@qq.com', '19522025110', 0);");
        }
        Integer imgCount = jdbc.queryForObject("SELECT COUNT(*) FROM `imgrecords`", Integer.class);
        if (imgCount != null && imgCount == 0) {
            jdbc.execute("INSERT INTO `imgrecords` VALUES (1275, 'http://localhost:9999/files/23dac24872da4462b95a4b38cb0eab1a/1.jpg', 'http://localhost:9999/files/29ced1fc7e9144f2b9952016bc57206e_result_1.jpg', '[\"97.36%\"]', '3.176秒', 0.50, 'best.onnx', 'admin', '2025-07-22 12:34:06', '[\"藻斑病\"]', '不使用Al', '未选择AI，无AI建议！');");
            jdbc.execute("INSERT INTO `imgrecords` VALUES (1276, 'http://localhost:9999/files/23dac24872da4462b95a4b38cb0eab1a/10.jpg', 'http://localhost:9999/files/e945b02cc3df4ae9aab4d6b505292f27_result_10.jpg', '[\"93.68%\"]', '0.181秒', 0.50, 'best.onnx', 'admin', '2025-07-22 12:34:07', '[\"茶盲蝽\"]', '不使用Al', '未选择AI，无AI建议！');");
            jdbc.execute("INSERT INTO `imgrecords` VALUES (1278, 'http://localhost:9999/files/23dac24872da4462b95a4b38cb0eab1a/11.jpg', 'http://localhost:9999/files/5d8cba78de8f407192d71159e2d39362_result_11.jpg', '[\"95.43%\"]', '0.196秒', 0.50, 'best.onnx', 'admin', '2025-07-22 12:34:07', '[\"赤叶枯病\"]', '不使用Al', '未选择AI，无AI建议！');");
            jdbc.execute("INSERT INTO `imgrecords` VALUES (1285, 'http://localhost:9999/files/23dac24872da4462b95a4b38cb0eab1a/3.jpg', 'http://localhost:9999/files/cfa3f4f4e69046c7a895657a4a564e01_result_3.jpg', '[\"94.55%\"]', '0.186秒', 0.50, 'best.onnx', 'admin', '2025-07-22 12:34:09', '[\"褐枯病\"]', '不使用Al', '未选择AI，无AI建议！');");
            jdbc.execute("INSERT INTO `imgrecords` VALUES (1289, 'http://localhost:9999/files/23dac24872da4462b95a4b38cb0eab1a/5.jpg', 'http://localhost:9999/files/88302f8d5a32489cb2f4ebab07b2ca30_result_5.jpg', '[\"98.34%\"]', '0.174秒', 0.50, 'best.onnx', 'admin', '2025-07-22 12:34:10', '[\"灰枯病\"]', '不使用Al', '未选择AI，无AI建议！');");
            jdbc.execute("INSERT INTO `imgrecords` VALUES (1293, 'http://localhost:9999/files/23dac24872da4462b95a4b38cb0eab1a/7.jpg', 'http://localhost:9999/files/d61ed92789b4490a970a72bea48d9ff5_result_7.jpg', '[\"97.21%\"]', '0.186秒', 0.50, 'best.onnx', 'admin', '2025-07-22 12:34:11', '[\"健康\"]', '不使用Al', '未选择AI，无AI建议！');");
        }
        
        // 插入首页组件数据
        initHomeData();
        
        System.out.println("Tables created successfully!");
    }
    
    private void initHomeData() {
        // 检查是否已有数据
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM home_data", Integer.class);
        if (count > 0) {
            return; // 已有数据，跳过
        }
        
        String insertSQL = "INSERT INTO home_data (category, name, value, unit, type) VALUES (?, ?, ?, ?, ?)";
        
        // 整体健康数据
        jdbc.update(insertSQL, "env-health", "整体健康分", "87", "分", "number");
        jdbc.update(insertSQL, "env-health", "环境健康分", "92", "分", "number");
        jdbc.update(insertSQL, "env-health", "生产健康分", "85", "分", "number");
        jdbc.update(insertSQL, "env-health", "销售健康分", "84", "分", "number");
        
        // 茶叶指标数据
        jdbc.update(insertSQL, "tea-indicators", "茶园面积", "8,520", "亩", "text");
        jdbc.update(insertSQL, "tea-indicators", "预测产量", "65.8", "吨", "text");
        jdbc.update(insertSQL, "tea-indicators", "预测产值", "4,326", "万", "text");
        jdbc.update(insertSQL, "tea-indicators", "农户数量", "1,248", "户", "text");
        
        // 销售数据
        jdbc.update(insertSQL, "tea-sales", "总销售额", "2,456.8", "万元", "text");
        jdbc.update(insertSQL, "tea-sales", "客单价", "186.5", "元", "text");
        jdbc.update(insertSQL, "tea-sales", "订单量", "13,576", "个", "text");
        jdbc.update(insertSQL, "tea-sales", "转化率", "12.8", "%", "text");
        
        // 品种分布数据
        jdbc.update(insertSQL, "tea-variety", "龙井", "35", "%", "number");
        jdbc.update(insertSQL, "tea-variety", "碧螺春", "20", "%", "number");
        jdbc.update(insertSQL, "tea-variety", "铁观音", "15", "%", "number");
        jdbc.update(insertSQL, "tea-variety", "毛峰", "18", "%", "number");
        jdbc.update(insertSQL, "tea-variety", "其他", "12", "%", "number");
        
        // 茶树茶龄数据
        jdbc.update(insertSQL, "tea-age", "1-5年", "25", "%", "number");
        jdbc.update(insertSQL, "tea-age", "6-10年", "35", "%", "number");
        jdbc.update(insertSQL, "tea-age", "11-15年", "30", "%", "number");
        jdbc.update(insertSQL, "tea-age", "16年以上", "10", "%", "number");
        
        // 采摘环节数据
        jdbc.update(insertSQL, "tea-harvest-pick", "当日采摘量", "425", "kg", "text");
        jdbc.update(insertSQL, "tea-harvest-pick", "目标完成率", "85", "%", "number");
        jdbc.update(insertSQL, "tea-harvest-pick", "采摘人员", "48", "人", "text");
        
        // 生产环节数据
        jdbc.update(insertSQL, "tea-harvest-production", "生产加工量", "380", "kg", "text");
        jdbc.update(insertSQL, "tea-harvest-production", "转化率", "76", "%", "number");
        jdbc.update(insertSQL, "tea-harvest-production", "生产批次", "6", "批", "text");
        
        // 包装环节数据
        jdbc.update(insertSQL, "tea-harvest-package", "包装量", "290", "kg", "text");
        jdbc.update(insertSQL, "tea-harvest-package", "包装率", "68", "%", "number");
        jdbc.update(insertSQL, "tea-harvest-package", "成品数量", "580", "盒", "text");
        
        // 汇总数据
        jdbc.update(insertSQL, "tea-harvest-summary", "今日产量", "290", "kg", "text");
        jdbc.update(insertSQL, "tea-harvest-summary", "同比增长", "12.5", "%", "number");
        jdbc.update(insertSQL, "tea-harvest-summary", "发货准备", "350", "盒", "text");
        
        // 销售渠道数据
        jdbc.update(insertSQL, "tea-channels", "淘宝", "38", "%", "number");
        jdbc.update(insertSQL, "tea-channels", "京东", "26", "%", "number");
        jdbc.update(insertSQL, "tea-channels", "小红书", "15", "%", "number");
        jdbc.update(insertSQL, "tea-channels", "拼多多", "12", "%", "number");
        jdbc.update(insertSQL, "tea-channels", "其他", "9", "%", "number");
        
        // 地区分布数据
        jdbc.update(insertSQL, "tea-regions", "浙江", "42", "%", "number");
        jdbc.update(insertSQL, "tea-regions", "上海", "18", "%", "number");
        jdbc.update(insertSQL, "tea-regions", "江苏", "12", "%", "number");
        jdbc.update(insertSQL, "tea-regions", "北京", "8", "%", "number");
        jdbc.update(insertSQL, "tea-regions", "广东", "6", "%", "number");
        jdbc.update(insertSQL, "tea-regions", "福建", "4", "%", "number");
        jdbc.update(insertSQL, "tea-regions", "安徽", "3", "%", "number");
        jdbc.update(insertSQL, "tea-regions", "山东", "2", "%", "number");
        jdbc.update(insertSQL, "tea-regions", "四川", "2", "%", "number");
        jdbc.update(insertSQL, "tea-regions", "其他", "3", "%", "number");
        
        // 库存分析数据
        jdbc.update(insertSQL, "tea-inventory", "特级", "320", "kg", "text");
        jdbc.update(insertSQL, "tea-inventory", "一级", "450", "kg", "text");
        jdbc.update(insertSQL, "tea-inventory", "二级", "380", "kg", "text");
        jdbc.update(insertSQL, "tea-inventory", "三级", "130", "kg", "text");
        
        // 库存盒数数据
        jdbc.update(insertSQL, "tea-inventory-boxes", "特级", "160", "盒", "text");
        jdbc.update(insertSQL, "tea-inventory-boxes", "一级", "225", "盒", "text");
        jdbc.update(insertSQL, "tea-inventory-boxes", "二级", "190", "盒", "text");
        jdbc.update(insertSQL, "tea-inventory-boxes", "三级", "65", "盒", "text");
        
        // 库存汇总数据
        jdbc.update(insertSQL, "tea-inventory-summary", "总库存量", "1280", "kg", "text");
        jdbc.update(insertSQL, "tea-inventory-summary", "预计可售", "28", "天", "text");
        
        // 添加客户评价星级数据
        jdbc.update(insertSQL, "tea-reviews-stars", "stars_1", "15", "次", "number");
        jdbc.update(insertSQL, "tea-reviews-stars", "stars_2", "32", "次", "number");
        jdbc.update(insertSQL, "tea-reviews-stars", "stars_3", "89", "次", "number");
        jdbc.update(insertSQL, "tea-reviews-stars", "stars_4", "186", "次", "number");
        jdbc.update(insertSQL, "tea-reviews-stars", "stars_5", "324", "次", "number");
        
        // 添加评价关键词数据
        jdbc.update(insertSQL, "tea-reviews-keywords", "包装", "28", "次", "number");
        jdbc.update(insertSQL, "tea-reviews-keywords", "味道淡", "23", "次", "number");
        jdbc.update(insertSQL, "tea-reviews-keywords", "发货慢", "19", "次", "number");
        jdbc.update(insertSQL, "tea-reviews-keywords", "破损", "15", "次", "number");
        jdbc.update(insertSQL, "tea-reviews-keywords", "价格高", "12", "次", "number");
        jdbc.update(insertSQL, "tea-reviews-keywords", "不新鲜", "9", "次", "number");
        jdbc.update(insertSQL, "tea-reviews-keywords", "品质好", "156", "次", "number");
        jdbc.update(insertSQL, "tea-reviews-keywords", "香味浓", "128", "次", "number");
        jdbc.update(insertSQL, "tea-reviews-keywords", "性价比", "94", "次", "number");
        
        // 添加热门话题数据
        jdbc.update(insertSQL, "tea-hot-topics", "春茶新品上市引关注", "2.8", "万", "number");
        jdbc.update(insertSQL, "tea-hot-topics", "龙井茶加工工艺分享", "1.9", "万", "number");
        jdbc.update(insertSQL, "tea-hot-topics", "茶叶保存方法讨论", "1.5", "万", "number");
        jdbc.update(insertSQL, "tea-hot-topics", "有机茶园认证话题", "1.2", "万", "number");
        jdbc.update(insertSQL, "tea-hot-topics", "茶文化传承讨论", "0.9", "万", "number");
        jdbc.update(insertSQL, "tea-hot-topics", "品茶技巧分享", "0.7", "万", "number");
        
        // 添加销售渠道详细数据
        jdbc.update(insertSQL, "tea-sales-channel", "淘宝", "38", "%", "number");
        jdbc.update(insertSQL, "tea-sales-channel", "京东", "26", "%", "number");
        jdbc.update(insertSQL, "tea-sales-channel", "小红书", "15", "%", "number");
        jdbc.update(insertSQL, "tea-sales-channel", "拼多多", "12", "%", "number");
        jdbc.update(insertSQL, "tea-sales-channel", "抖音", "9", "%", "number");
        
        System.out.println("Home data initialized successfully!");
    }
}