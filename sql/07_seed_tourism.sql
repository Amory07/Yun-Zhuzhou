-- 云-株洲 UI 数据：景点图片、1—6 日主题路线、非遗与文创
SET NAMES utf8mb4;
UPDATE `zz_scenic_spot` SET `cover_url` = CONCAT('/uploads/spots/', `id`, '.jpg');
UPDATE `zz_route` SET `route_name`='寻根祭祖 · 炎帝陵经典 1 日',`theme`='古',`days`=1,`budget_min`=320,`budget_max`=400,`intro`='{"summary":"以炎帝陵为核心，串联神农城炎帝文化主题公园，适合首次到访株洲、时间只有一天的游客。","highlights":["炎帝陵祭祀区与神农大殿","神农城炎帝文化主题公园","湘江风光带夜景"],"budget":{"foodBudget":110,"stayBudget":0,"transportBudget":90,"ticketBudget":160},"days":[{"day":1,"title":"炎帝陵—神农城—湘江夜景","morning":"上午抵达炎帝陵景区，参观神农大殿、陵殿、华夏广场，观看祭典文化展陈。","afternoon":"下午前往神农城炎帝文化主题公园，登神农塔俯瞰城市，逛神农湖与博物馆。","evening":"傍晚到湘江风光带散步，在河西夜市品尝醴陵小炒肉、攸县米粉。","meals":"炎陵黄桃、艾叶米馃、醴陵小炒肉","hotel":"当日往返，不住宿","transport":"高铁至株洲西站，包车/自驾前往炎帝陵，景区内换乘","foodBudget":110,"stayBudget":0,"transportBudget":90,"ticketBudget":160}]}',`cover_url`='/uploads/spots/1.jpg',`status`=1 WHERE `id`=1;
UPDATE `zz_route` SET `route_name`='红色初心 · 炎陵茶陵 2 日',`theme`='红',`days`=2,`budget_min`=720,`budget_max`=800,`intro`='{"summary":"走访炎帝陵、红军标语博物馆、茶陵工农兵政府旧址与云阳山，适合红色研学与亲子教育。","highlights":["红军标语博物馆","茶陵县工农兵政府旧址","云阳山风景区"],"budget":{"foodBudget":230,"stayBudget":220,"transportBudget":170,"ticketBudget":140},"days":[{"day":1,"title":"炎帝陵—红军标语博物馆","morning":"上午祭拜炎帝陵，重点参观祭祀区与神农大殿。","afternoon":"下午到炎陵县红军标语博物馆，了解151处红军标语背后的革命历史。","evening":"入住炎陵县城，品尝客家酿豆腐、艾叶米馃。","meals":"客家酿豆腐、炎陵白鹅、艾叶米馃","hotel":"炎陵县城精品酒店/民宿","transport":"高铁至株洲西，转大巴/包车至炎陵","foodBudget":120,"stayBudget":220,"transportBudget":90,"ticketBudget":110},{"day":2,"title":"茶陵工农兵政府旧址—云阳山","morning":"上午前往茶陵县工农兵政府旧址，参观红色政权诞生地。","afternoon":"下午登云阳山，游南岳宫、云阳仙，返程株洲市区。","evening":"返回市区，结束行程。","meals":"茶陵牛杂、秩堂豆腐","hotel":"当日返程","transport":"包车/自驾，茶陵至株洲市区约1.5小时","foodBudget":110,"stayBudget":0,"transportBudget":80,"ticketBudget":30}]}',`cover_url`='/uploads/spots/6.jpg',`status`=1 WHERE `id`=2;
UPDATE `zz_route` SET `route_name`='生态康养 · 神农谷酒仙湖 3 日',`theme`='绿',`days`=3,`budget_min`=1240,`budget_max`=1320,`intro`='{"summary":"深入神农谷、云上大院、梨树洲与酒仙湖，以森林康养、溪谷徒步和湖岛休闲为主。","highlights":["神农谷镜花溪大峡谷","云上大院茶盐古道","酒仙湖游船与环湖骑行"],"budget":{"foodBudget":290,"stayBudget":720,"transportBudget":270,"ticketBudget":200},"days":[{"day":1,"title":"神农谷国家森林公园","morning":"上午进入神农谷，沿镜花溪大峡谷木栈道徒步。","afternoon":"下午游珠帘瀑布、黑龙潭，傍晚入住景区周边民宿。","evening":"山间散步，品尝炎陵黄桃与农家菜。","meals":"炎陵黄桃、农家腊肉、山野菜","hotel":"神农谷景区民宿","transport":"高铁至株洲西，包车至炎陵十都镇","foodBudget":100,"stayBudget":260,"transportBudget":110,"ticketBudget":58},{"day":2,"title":"云上大院—梨树洲","morning":"上午前往云上大院，走茶盐古道、看高山杜鹃。","afternoon":"下午到梨树洲，登观景台看云海，探访高山村落。","evening":"入住梨树洲农家乐，体验高山夜话。","meals":"高山蔬菜、土鸡、竹笋","hotel":"梨树洲农家乐","transport":"包车/自驾山路","foodBudget":100,"stayBudget":240,"transportBudget":100,"ticketBudget":60},{"day":3,"title":"酒仙湖环湖休闲","morning":"上午前往酒仙湖，乘游船游湖，登攸女仙境。","afternoon":"下午环湖骑行或体验水上项目，返程。","evening":"返回株洲市区。","meals":"攸县香干、酒埠江鱼宴","hotel":"当日返程","transport":"包车/自驾至攸县酒埠江","foodBudget":90,"stayBudget":0,"transportBudget":60,"ticketBudget":82}]}',`cover_url`='/uploads/spots/2.jpg',`status`=1 WHERE `id`=3;
UPDATE `zz_route` SET `route_name`='工业文明 · 陶瓷谷赛车场 4 日',`theme`='蓝',`days`=4,`budget_min`=1740,`budget_max`=1820,`intro`='{"summary":"从醴陵陶瓷谷到株洲国际赛车场，串联先农坛、芋园与神农城，感受工业文明与城市活力。","highlights":["中国陶瓷谷与醴陵瓷谷","先农坛红色旧址","株洲国际赛车场","方特欢乐世界"],"budget":{"foodBudget":400,"stayBudget":660,"transportBudget":280,"ticketBudget":440},"days":[{"day":1,"title":"中国陶瓷谷—醴陵瓷谷","morning":"上午参观中国陶瓷谷、醴陵陶瓷博物馆。","afternoon":"下午在陶瓷工坊体验釉下五彩绘制，逛瓷器口文化街。","evening":"入住醴陵市区，品尝醴陵小炒肉、炒粉。","meals":"醴陵小炒肉、醴陵炒粉","hotel":"醴陵市区酒店","transport":"高铁至醴陵东站/株洲西站转车","foodBudget":100,"stayBudget":220,"transportBudget":80,"ticketBudget":60},{"day":2,"title":"先农坛—芋园","morning":"上午参观先农坛，了解毛泽东考察湖南农民运动的历史。","afternoon":"下午游芋园文化旅游景区，感受渌口人文。","evening":"返回株洲市区。","meals":"醴陵焙肉、渌口河鲜","hotel":"株洲市区酒店","transport":"包车/公交","foodBudget":90,"stayBudget":220,"transportBudget":60,"ticketBudget":40},{"day":3,"title":"赛车场—神农城","morning":"上午到株洲国际赛车场，体验卡丁车/赛道参观。","afternoon":"下午游神农城，登神农塔、逛博物馆。","evening":"湘江风光带夜景。","meals":"株洲口味虾、攸县米粉","hotel":"株洲市区酒店","transport":"自驾/打车","foodBudget":100,"stayBudget":220,"transportBudget":70,"ticketBudget":120},{"day":4,"title":"方特欢乐世界","morning":"全天游玩株洲方特欢乐世界，体验主题项目。","afternoon":"继续园区项目，观看演出。","evening":"返程。","meals":"园区简餐","hotel":"当日返程","transport":"公交/打车","foodBudget":110,"stayBudget":0,"transportBudget":70,"ticketBudget":220}]}',`cover_url`='/uploads/spots/15.jpg',`status`=1 WHERE `id`=4;
UPDATE `zz_route` SET `route_name`='瓷艺体验 · 醴陵深度 5 日',`theme`='蓝',`days`=5,`budget_min`=2140,`budget_max`=2220,`intro`='{"summary":"以醴陵瓷艺为主线，结合先农坛、芋园、方特与神农城，适合慢游与亲子研学。","highlights":["釉下五彩瓷绘制","醴陵瓷谷夜景","方特亲子项目"],"budget":{"foodBudget":500,"stayBudget":880,"transportBudget":320,"ticketBudget":480},"days":[{"day":1,"title":"抵达醴陵·瓷谷初探","morning":"抵达醴陵，参观陶瓷博物馆。","afternoon":"逛瓷器口古街，了解陶瓷外销历史。","evening":"渌江桥夜景与小吃。","meals":"醴陵炒粉、小炒肉","hotel":"醴陵市区酒店","transport":"高铁至醴陵东站","foodBudget":100,"stayBudget":220,"transportBudget":60,"ticketBudget":50},{"day":2,"title":"釉下五彩手作","morning":"全天在工坊学习拉坯、绘瓷。","afternoon":"完成个人瓷器作品，等待烧制。","evening":"自由活动。","meals":"醴陵家常菜","hotel":"醴陵市区酒店","transport":"步行/打车","foodBudget":100,"stayBudget":220,"transportBudget":40,"ticketBudget":120},{"day":3,"title":"先农坛—芋园","morning":"参观先农坛。","afternoon":"游芋园文化旅游景区。","evening":"返回醴陵。","meals":"醴陵焙肉、渌口河鲜","hotel":"醴陵市区酒店","transport":"包车","foodBudget":100,"stayBudget":220,"transportBudget":80,"ticketBudget":40},{"day":4,"title":"方特欢乐世界","morning":"前往株洲方特，全天游玩。","afternoon":"体验亲子项目与演出。","evening":"入住株洲市区。","meals":"园区简餐","hotel":"株洲市区酒店","transport":"包车/城际公交","foodBudget":100,"stayBudget":220,"transportBudget":80,"ticketBudget":220},{"day":5,"title":"神农城—返程","morning":"游神农城、株洲博物馆。","afternoon":"湘江风光带购物，返程。","evening":"返程。","meals":"株洲小吃","hotel":"当日返程","transport":"高铁/自驾","foodBudget":100,"stayBudget":0,"transportBudget":60,"ticketBudget":50}]}',`cover_url`='/uploads/spots/15.jpg',`status`=1 WHERE `id`=5;
UPDATE `zz_route` SET `route_name`='长株潭联游 · 株洲全景 6 日',`theme`='橙',`days`=6,`budget_min`=2940,`budget_max`=3020,`intro`='{"summary":"六天覆盖炎帝陵、神农谷、酒仙湖、陶瓷谷、方特与神农城，适合长假深度游与家庭出游。","highlights":["炎帝陵寻根","神农谷森林康养","酒仙湖水上运动","醴陵陶瓷手作","方特亲子","神农城城市休闲"],"budget":{"foodBudget":680,"stayBudget":1280,"transportBudget":420,"ticketBudget":600},"days":[{"day":1,"title":"株洲市区—神农城","morning":"抵达株洲，游神农城、博物馆。","afternoon":"湘江风光带、株洲规划展览馆。","evening":"河西夜市。","meals":"株洲口味虾、攸县米粉","hotel":"株洲市区酒店","transport":"高铁至株洲西站","foodBudget":110,"stayBudget":220,"transportBudget":50,"ticketBudget":40},{"day":2,"title":"炎帝陵寻根","morning":"前往炎帝陵祭祖。","afternoon":"参观神农大殿、皇山碑林。","evening":"入住炎陵县城。","meals":"炎陵黄桃、客家菜","hotel":"炎陵县城酒店","transport":"包车","foodBudget":110,"stayBudget":220,"transportBudget":100,"ticketBudget":160},{"day":3,"title":"神农谷—云上大院","morning":"神农谷徒步。","afternoon":"云上大院茶盐古道。","evening":"入住梨树洲/云上大院民宿。","meals":"山野菜、土鸡","hotel":"高山民宿","transport":"包车","foodBudget":110,"stayBudget":260,"transportBudget":100,"ticketBudget":100},{"day":4,"title":"酒仙湖","morning":"酒仙湖游船。","afternoon":"环湖骑行/水上项目。","evening":"入住攸县。","meals":"酒埠江鱼宴、攸县香干","hotel":"攸县酒店","transport":"包车","foodBudget":110,"stayBudget":240,"transportBudget":80,"ticketBudget":82},{"day":5,"title":"陶瓷谷—先农坛","morning":"中国陶瓷谷、陶瓷博物馆。","afternoon":"釉下五彩手作、先农坛。","evening":"入住醴陵。","meals":"醴陵小炒肉、炒粉","hotel":"醴陵酒店","transport":"包车","foodBudget":120,"stayBudget":240,"transportBudget":60,"ticketBudget":120},{"day":6,"title":"方特—返程","morning":"方特欢乐世界。","afternoon":"园区游玩后返程。","evening":"返程。","meals":"园区简餐","hotel":"当日返程","transport":"包车/高铁","foodBudget":120,"stayBudget":0,"transportBudget":30,"ticketBudget":98}]}',`cover_url`='/uploads/spots/5.jpg',`status`=1 WHERE `id`=6;
DELETE FROM `zz_route_spot` WHERE `route_id` BETWEEN 1 AND 6;
INSERT INTO `zz_route_spot` (`route_id`,`spot_id`,`day_no`,`sort_no`,`stay_minutes`) VALUES
(1,1,1,1,180),
(1,5,1,2,120),
(2,1,1,1,180),
(2,6,1,2,90),
(2,9,2,1,90),
(2,3,2,2,120),
(3,2,1,1,240),
(3,17,2,1,180),
(3,18,2,2,120),
(3,7,3,1,180),
(4,15,1,1,240),
(4,24,2,1,90),
(4,8,2,2,90),
(4,22,3,1,120),
(4,5,3,2,120),
(4,4,4,1,300),
(5,15,1,1,180),
(5,15,2,1,180),
(5,24,3,1,90),
(5,8,3,2,90),
(5,4,4,1,300),
(5,5,5,1,120),
(5,22,5,2,90),
(6,5,1,1,120),
(6,1,2,1,180),
(6,2,3,1,240),
(6,17,3,2,120),
(6,7,4,1,180),
(6,15,5,1,180),
(6,24,5,2,90),
(6,4,6,1,300);
UPDATE `zz_ich_project` SET `project_name`='炎帝陵祭典',`level`=1,`category`='民俗',`inheritor`='炎陵县炎帝陵祭典传承人',`region_id`=8,`workshop_name`='炎帝陵景区',`intro`='历史：自宋代建陵庙以来形成官祭与民祭并行的完整规制。
体验：清明/重阳可参与公祭观礼，平日可看祭典展陈与乐舞表演。
地址：炎陵县鹿原镇炎帝陵景区。
人均预算：门票+讲解约160元。',`status`=1 WHERE `id`=1;
UPDATE `zz_ich_project` SET `project_name`='醴陵釉下五彩瓷烧制技艺',`level`=1,`category`='传统技艺',`inheritor`='醴陵釉下五彩瓷传承人',`region_id`=9,`workshop_name`='中国陶瓷谷',`intro`='历史：醴陵窑炉火自东汉燃起，清末民初釉下五彩闻名世界。
体验：陶瓷谷工坊可体验拉坯、绘瓷、烧制，约2—3小时。
地址：醴陵市中国陶瓷谷。
人均预算：手作体验+烧制约120—260元。',`status`=1 WHERE `id`=2;
UPDATE `zz_ich_project` SET `project_name`='朱亭传说',`level`=2,`category`='民间文学',`inheritor`='朱亭镇民间传承人',`region_id`=5,`workshop_name`='朱亭古镇',`intro`='内容：涵盖朱亭古街、码头、名人风物。
体验：朱亭古镇漫步，听讲解员讲述老街故事。
地址：渌口区朱亭镇。
人均预算：免费—60元。',`status`=1 WHERE `id`=3;
UPDATE `zz_ich_project` SET `project_name`='客家火龙',`level`=2,`category`='传统舞蹈',`inheritor`='茶陵客家火龙传承人',`region_id`=7,`workshop_name`='茶陵县桃坑乡',`intro`='体验：节庆夜晚可看火龙巡游，火龙由稻草、竹篾扎制。
地址：茶陵县桃坑乡、江口乡一带。
人均预算：免费—80元。',`status`=1 WHERE `id`=4;
UPDATE `zz_ich_project` SET `project_name`='星子灯',`level`=2,`category`='传统舞蹈',`inheritor`='醴陵星子灯传承人',`region_id`=9,`workshop_name`='醴陵市白兔潭镇',`intro`='体验：春节/元宵期间在白兔潭镇可看巡游。
地址：醴陵市白兔潭镇田心村。
人均预算：免费—60元。',`status`=1 WHERE `id`=5;
UPDATE `zz_ich_project` SET `project_name`='槚山皮影',`level`=2,`category`='传统戏剧',`inheritor`='攸县槚山皮影传承人',`region_id`=6,`workshop_name`='攸县槚山',`intro`='体验：可预约小型皮影戏演出，时长约40分钟。
地址：攸县槚山乡。
人均预算：60—120元。',`status`=1 WHERE `id`=6;
UPDATE `zz_ich_project` SET `project_name`='茶陵湘剧',`level`=2,`category`='传统戏剧',`inheritor`='茶陵县湘剧团',`region_id`=7,`workshop_name`='茶陵县湘剧团',`intro`='体验：茶陵湘剧团剧场演出，需提前查档期。
地址：茶陵县城区。
人均预算：80—160元。',`status`=1 WHERE `id`=7;
UPDATE `zz_ich_project` SET `project_name`='株洲剪纸',`level`=2,`category`='传统美术',`inheritor`='株洲剪纸传承人',`region_id`=4,`workshop_name`='株洲市文化馆',`intro`='体验：文化馆非遗展示馆可看剪纸演示并动手体验。
地址：株洲市文化馆一楼非遗展示馆。
人均预算：免费—80元。',`status`=1 WHERE `id`=8;
UPDATE `zz_ich_project` SET `project_name`='攸县打铁水',`level`=2,`category`='传统技艺',`inheritor`='攸县打铁水传承人',`region_id`=6,`workshop_name`='攸县补锅匠人',`intro`='体验：节庆夜间表演，需保持安全距离。
地址：攸县。
人均预算：免费—100元。',`status`=1 WHERE `id`=9;
UPDATE `zz_ich_project` SET `project_name`='渌口酒曲制作技艺',`level`=2,`category`='传统技艺',`inheritor`='渌口酒曲传承人',`region_id`=5,`workshop_name`='渌口区',`intro`='体验：酒坊参观与品鉴，需预约。
地址：渌口区。
人均预算：80—180元。',`status`=1 WHERE `id`=10;
UPDATE `zz_ich_project` SET `project_name`='青山大筒制作技艺',`level`=2,`category`='传统技艺',`inheritor`='袁清山',`region_id`=4,`workshop_name`='芦淞区',`intro`='体验：乐器工坊参观，了解蒙皮、琴筒制作。
地址：芦淞区。
人均预算：免费—60元。',`status`=1 WHERE `id`=11;
UPDATE `zz_ich_project` SET `project_name`='炎陵畲族三月三习俗',`level`=2,`category`='民俗',`inheritor`='洋岐畲族村',`region_id`=8,`workshop_name`='炎陵县十都镇洋岐畲族村',`intro`='体验：农历三月三前后可参与畲族文化节。
地址：炎陵县十都镇洋岐畲族村。
人均预算：免费—100元。',`status`=1 WHERE `id`=12;
UPDATE `zz_ich_project` SET `project_name`='三人龙',`level`=2,`category`='传统舞蹈',`inheritor`='炎陵三人龙传承人',`region_id`=8,`workshop_name`='炎陵县',`intro`='体验：节庆巡游。
地址：炎陵县。
人均预算：免费。',`status`=1 WHERE `id`=13;
UPDATE `zz_ich_project` SET `project_name`='苏区歌谣',`level`=2,`category`='民间文学',`inheritor`='炎陵苏区歌谣传承人',`region_id`=8,`workshop_name`='炎陵县',`intro`='体验：红色研学课程中可学唱。
地址：炎陵县。
人均预算：免费—50元。',`status`=1 WHERE `id`=14;
UPDATE `zz_ich_project` SET `project_name`='客家山歌',`level`=2,`category`='传统音乐',`inheritor`='炎陵客家山歌传承人',`region_id`=8,`workshop_name`='炎陵县',`intro`='体验：节庆对歌活动。
地址：炎陵县。
人均预算：免费。',`status`=1 WHERE `id`=15;
UPDATE `zz_ich_project` SET `project_name`='炎帝传说',`level`=2,`category`='民间文学',`inheritor`='炎陵县民间传承人',`region_id`=8,`workshop_name`='炎帝陵景区',`intro`='体验：炎帝陵讲解与研学课程。
地址：炎陵县鹿原镇。
人均预算：含在景区讲解内。',`status`=1 WHERE `id`=16;
UPDATE `zz_ich_project` SET `project_name`='云阳山南岳宫庙会',`level`=2,`category`='民俗',`inheritor`='云阳山南岳宫',`region_id`=7,`workshop_name`='茶陵云阳山',`intro`='体验：庙会期间登山祈福。
地址：茶陵云阳山风景区。
人均预算：门票+香火约60—120元。',`status`=1 WHERE `id`=17;
UPDATE `zz_ich_project` SET `project_name`='长沙花鼓戏湘东路子',`level`=2,`category`='传统戏剧',`inheritor`='株洲花鼓戏传承人',`region_id`=4,`workshop_name`='株洲市',`intro`='体验：剧场/文化馆演出。
地址：株洲市区。
人均预算：60—120元。',`status`=1 WHERE `id`=18;
UPDATE `zz_ich_project` SET `project_name`='醴陵小炒肉烹饪技艺',`level`=3,`category`='传统技艺',`inheritor`='醴陵餐饮传承人',`region_id`=9,`workshop_name`='醴陵市',`intro`='体验：一江两岸餐馆现点现炒。
地址：醴陵市。
人均预算：40—80元。',`status`=1 WHERE `id`=19;
UPDATE `zz_ich_project` SET `project_name`='攸县豆腐制作技艺',`level`=3,`category`='传统技艺',`inheritor`='攸县八月煌·南国宏豆',`region_id`=6,`workshop_name`='攸县',`intro`='体验：非遗工坊参观豆腐制作流程。
地址：攸县。
人均预算：30—60元。',`status`=1 WHERE `id`=20;
UPDATE `zz_ich_project` SET `project_name`='醴陵炒粉',`level`=3,`category`='传统技艺',`inheritor`='醴陵餐饮传承人',`region_id`=9,`workshop_name`='醴陵市',`intro`='体验：夜市现炒。
地址：醴陵市。
人均预算：15—30元。',`status`=1 WHERE `id`=21;
UPDATE `zz_ich_project` SET `project_name`='攸县米粉',`level`=3,`category`='传统技艺',`inheritor`='攸县米粉传承人',`region_id`=6,`workshop_name`='攸县',`intro`='体验：早餐店品尝。
地址：攸县。
人均预算：10—20元。',`status`=1 WHERE `id`=22;
UPDATE `zz_ich_project` SET `project_name`='茶陵腐乳',`level`=3,`category`='传统技艺',`inheritor`='茶陵腐乳传承人',`region_id`=7,`workshop_name`='茶陵县',`intro`='体验：作坊参观与品尝。
地址：茶陵县。
人均预算：20—50元。',`status`=1 WHERE `id`=23;
UPDATE `zz_ich_project` SET `project_name`='醴陵焙肉制作',`level`=3,`category`='传统技艺',`inheritor`='醴陵焙肉传承人',`region_id`=9,`workshop_name`='醴陵市',`intro`='体验：餐馆品尝/礼盒购买。
地址：醴陵市。
人均预算：40—80元。',`status`=1 WHERE `id`=24;
DELETE FROM `zz_product`;
INSERT INTO `zz_product` (`product_name`,`ich_id`,`price`,`cover_url`,`intro`,`status`) VALUES
('醴陵釉下五彩瓷茶具',2,268,'/uploads/spots/15.jpg','釉下五彩手绘茶具，含一壶四杯，适合日常使用与送礼。',1),
('炎帝陵祈福文创礼盒',1,128,'/uploads/spots/1.jpg','含祈福牌、炎帝文化手册与本地黄桃干。',1),
('攸县香干礼盒',20,58,'/uploads/spots/7.jpg','攸县非遗豆腐技艺制作，真空装即食。',1),
('醴陵小炒肉预制菜',19,68,'/uploads/spots/15.jpg','醴陵小炒肉调味包与鲜肉组合，加热即食。',1),
('株洲剪纸装裱画',8,168,'/uploads/spots/5.jpg','株洲剪纸非遗纹样装裱，含炎帝文化与工业文明题材。',1),
('星子灯文创夜灯',5,198,'/uploads/spots/15.jpg','以星子灯为原型的桌面夜灯，暖光可调。',1);
