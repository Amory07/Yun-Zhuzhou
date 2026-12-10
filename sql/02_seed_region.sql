-- 云-株洲 文旅平台初始化脚本，由 tools/gen_sql.py 生成
-- 字符集 utf8mb4 / 排序规则 utf8mb4_general_ci / MySQL 8.0+
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;
INSERT INTO `zz_region` (`id`,`region_code`,`name`,`region_type`,`sort_no`) VALUES
(1,'430201','荷塘区',1,1),
(2,'430202','芦淞区',1,2),
(3,'430203','石峰区',1,3),
(4,'430204','天元区',1,4),
(5,'430211','渌口区',1,5),
(6,'430223','攸县',2,6),
(7,'430224','茶陵县',2,7),
(8,'430225','炎陵县',2,8),
(9,'430281','醴陵市',3,9);
