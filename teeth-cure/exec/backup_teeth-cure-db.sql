-- MySQL dump 10.13  Distrib 8.0.45, for Linux (x86_64)
--
-- Host: localhost    Database: teeth-cure-db
-- ------------------------------------------------------
-- Server version	8.0.45

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `accounts`
--

DROP TABLE IF EXISTS `accounts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `accounts` (
  `accounts_id` bigint NOT NULL AUTO_INCREMENT,
  `users_id` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `password` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted_at` datetime DEFAULT NULL,
  PRIMARY KEY (`accounts_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `accounts`
--

LOCK TABLES `accounts` WRITE;
/*!40000 ALTER TABLE `accounts` DISABLE KEYS */;
INSERT INTO `accounts` VALUES (1,'dummy_world12','d27c5b2db7dc392a0cfeb18b9782f34709d1dea7bdb8dd7209f6d4c7387c7910','2026-03-30 00:23:54','2026-03-30 00:23:54',NULL),(2,'brenda98','4b55b6b48d85db7c1ff0b11729124d7b4db5cb10b35594c059ecb64fcc7f6499','2026-03-30 09:24:02','2026-03-30 09:24:02',NULL),(3,'user1','056e84183058806ca077b74bbf0aeeb544c30c8a0dd800295a87b7054a1afc6a','2026-03-30 09:29:31','2026-03-30 09:29:31',NULL),(4,'wjstjddbs1998','4b55b6b48d85db7c1ff0b11729124d7b4db5cb10b35594c059ecb64fcc7f6499','2026-03-30 09:56:56','2026-03-30 09:56:56',NULL),(5,'test1234','d27c5b2db7dc392a0cfeb18b9782f34709d1dea7bdb8dd7209f6d4c7387c7910','2026-03-30 09:59:27','2026-03-30 09:59:27',NULL);
/*!40000 ALTER TABLE `accounts` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `brushing_logs`
--

DROP TABLE IF EXISTS `brushing_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `brushing_logs` (
  `brushing_logs_id` bigint NOT NULL AUTO_INCREMENT,
  `profiles_id` bigint NOT NULL,
  `characters_id` bigint NOT NULL,
  `is_succeed` tinyint(1) NOT NULL,
  `duration_sec` int NOT NULL,
  `purification_percent` int NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`brushing_logs_id`)
) ENGINE=InnoDB AUTO_INCREMENT=28 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `brushing_logs`
--

LOCK TABLES `brushing_logs` WRITE;
/*!40000 ALTER TABLE `brushing_logs` DISABLE KEYS */;
INSERT INTO `brushing_logs` VALUES (1,35,1,0,60,50,'2026-03-30 10:00:10','2026-03-30 10:00:10'),(2,36,4,1,60,100,'2026-03-30 10:01:54','2026-03-30 10:01:54'),(3,1,11,1,60,100,'2026-03-30 10:03:18','2026-03-30 10:03:18'),(4,36,3,1,60,100,'2026-03-30 10:04:35','2026-03-30 10:04:35'),(5,36,2,1,60,100,'2026-03-30 10:06:59','2026-03-30 10:06:59'),(6,36,6,1,60,100,'2026-03-30 10:11:32','2026-03-30 10:11:32'),(7,1,12,0,60,50,'2026-03-30 10:16:35','2026-03-30 10:16:35'),(8,36,1,1,60,100,'2026-03-30 10:22:54','2026-03-30 10:22:54'),(9,36,10,1,60,100,'2026-03-30 10:27:19','2026-03-30 10:27:19'),(10,36,11,0,60,1,'2026-03-30 10:33:51','2026-03-30 10:33:51'),(11,37,2,0,60,50,'2026-03-30 10:40:25','2026-03-30 10:40:25'),(12,37,4,0,60,50,'2026-03-30 10:41:45','2026-03-30 10:41:45'),(13,37,6,1,60,100,'2026-03-30 10:43:12','2026-03-30 10:43:12'),(14,37,3,1,60,100,'2026-03-30 10:46:31','2026-03-30 10:46:31'),(15,37,2,1,60,100,'2026-03-30 10:48:11','2026-03-30 10:48:11'),(16,37,4,1,60,100,'2026-03-30 10:49:37','2026-03-30 10:49:37'),(17,37,1,1,60,100,'2026-03-30 10:51:04','2026-03-30 10:51:04'),(18,37,9,1,60,100,'2026-03-30 10:52:40','2026-03-30 10:52:40'),(19,37,8,0,60,1,'2026-03-30 10:54:11','2026-03-30 10:54:11'),(20,37,5,1,60,100,'2026-03-30 10:55:57','2026-03-30 10:55:57'),(21,37,11,1,60,100,'2026-03-30 10:57:20','2026-03-30 10:57:20'),(22,37,11,0,60,1,'2026-03-30 10:58:51','2026-03-30 10:58:51'),(23,37,11,0,60,1,'2026-03-30 11:05:14','2026-03-30 11:05:14'),(24,37,7,0,60,1,'2026-03-30 11:06:41','2026-03-30 11:06:41'),(25,37,10,0,60,1,'2026-03-30 11:08:50','2026-03-30 11:08:50'),(26,37,8,1,60,100,'2026-03-30 11:11:31','2026-03-30 11:11:31'),(27,37,11,0,60,1,'2026-03-30 11:13:31','2026-03-30 11:13:31');
/*!40000 ALTER TABLE `brushing_logs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `characters`
--

DROP TABLE IF EXISTS `characters`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `characters` (
  `characters_id` bigint NOT NULL AUTO_INCREMENT,
  `regions_id` bigint NOT NULL,
  `characters_name` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL,
  `is_default` tinyint(1) NOT NULL,
  `characters_story_video_url` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `characters_main_image_url` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted_at` datetime DEFAULT NULL,
  `characters_description` text COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`characters_id`)
) ENGINE=InnoDB AUTO_INCREMENT=26 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `characters`
--

LOCK TABLES `characters` WRITE;
/*!40000 ALTER TABLE `characters` DISABLE KEYS */;
INSERT INTO `characters` VALUES (1,1,'아쿠아티스',0,'https://j14b208.p.ssafy.io/teeth-cure/characters/videos/AquaTeeth.mp4','https://j14b208.p.ssafy.io/teeth-cure/characters/images/AquaTeeth.png','2026-03-30 00:23:54','2026-03-30 01:44:48',NULL,'시원한 물살로 입안을 헹궈주는 가글 요정'),(2,1,'버블티스',0,'https://j14b208.p.ssafy.io/teeth-cure/characters/videos/BubbleTeeth.mp4','https://j14b208.p.ssafy.io/teeth-cure/characters/images/BubbleTeeth.png','2026-03-30 00:23:54','2026-03-30 01:44:48',NULL,'톡톡 터지는 거품으로 이물질 제거'),(3,1,'민티스',0,'https://j14b208.p.ssafy.io/teeth-cure/characters/videos/MinTeeth.mp4','https://j14b208.p.ssafy.io/teeth-cure/characters/images/MinTeeth.png','2026-03-30 00:23:54','2026-03-30 01:44:48',NULL,'상쾌한 허브 잎으로 입안을 향긋하게 함'),(4,1,'소다티스',0,'https://j14b208.p.ssafy.io/teeth-cure/characters/videos/SodaTeeth.mp4','https://j14b208.p.ssafy.io/teeth-cure/characters/images/SodaTeeth.png','2026-03-30 00:23:54','2026-03-30 01:44:48',NULL,'하얀 가루 눈을 내려 치아를 하얗게 만드는 요정'),(5,1,'스파키스',1,'https://j14b208.p.ssafy.io/teeth-cure/characters/videos/Sparkyis.mp4','https://j14b208.p.ssafy.io/teeth-cure/characters/images/Sparkyis.png','2026-03-30 00:23:54','2026-03-30 01:44:48',NULL,'몽글몽글한 비눗방울 거품 마법'),(6,1,'써니티스',0,'https://j14b208.p.ssafy.io/teeth-cure/characters/videos/SunnyTeeth.mp4','https://j14b208.p.ssafy.io/teeth-cure/characters/images/SunnyTeeth.png','2026-03-30 00:23:54','2026-03-30 01:44:48',NULL,'아침 햇살처럼 상쾌한 아침 양치 담당'),(7,2,'베리티스',0,'https://j14b208.p.ssafy.io/teeth-cure/characters/videos/BerryTeeth.mp4','https://j14b208.p.ssafy.io/teeth-cure/characters/images/BerryTeeth.png','2026-03-30 00:23:54','2026-03-30 01:44:48',NULL,'비타민 가득한 포도 향 마법'),(8,2,'체리티스',0,'https://j14b208.p.ssafy.io/teeth-cure/characters/videos/CherryTeeth.mp4','https://j14b208.p.ssafy.io/teeth-cure/characters/images/CherryTeeth.png','2026-03-30 00:23:54','2026-03-30 01:44:48',NULL,'귀여운 체리 방울을 달고 다니는 상큼함 담당'),(9,2,'피치티스',0,'https://j14b208.p.ssafy.io/teeth-cure/characters/videos/PeachTeeth.mp4','https://j14b208.p.ssafy.io/teeth-cure/characters/images/PeachTeeth.png','2026-03-30 00:23:54','2026-03-30 01:44:48',NULL,'달콤한 복숭아 향기로 양치를 즐겁게 함'),(10,2,'슈가티스',0,'https://j14b208.p.ssafy.io/teeth-cure/characters/videos/SugarTeeth.mp4','https://j14b208.p.ssafy.io/teeth-cure/characters/images/SugarTeeth.png','2026-03-30 00:23:54','2026-03-30 01:44:48',NULL,'단 것을 먹은 후 즉시 출동하는 관리 요정'),(11,2,'태피티스',0,'https://j14b208.p.ssafy.io/teeth-cure/characters/videos/TaffyTeeth.mp4','https://j14b208.p.ssafy.io/teeth-cure/characters/images/TaffyTeeth.png','2026-03-30 00:23:54','2026-03-30 01:44:48',NULL,'끈적이는 젤리를 말끔히 떼어내는 요정'),(12,3,'크리스탈티스',0,'https://j14b208.p.ssafy.io/teeth-cure/characters/videos/CrystalTeeth.mp4','https://j14b208.p.ssafy.io/teeth-cure/characters/images/CrystalTeeth.png','2026-03-30 00:23:54','2026-03-30 01:44:48',NULL,'보석처럼 단단하고 투명한 치아 코팅'),(13,3,'글리머티스',0,'https://j14b208.p.ssafy.io/teeth-cure/characters/videos/GlimmerTeeth.mp4','https://j14b208.p.ssafy.io/teeth-cure/characters/images/GlimmerTeeth.png','2026-03-30 00:23:54','2026-03-30 01:44:48',NULL,'별빛 가루를 뿌려 이를 하얗게 빛냄'),(14,3,'솔티스',0,'https://j14b208.p.ssafy.io/teeth-cure/characters/videos/SalTeeth.mp4','https://j14b208.p.ssafy.io/teeth-cure/characters/images/SalTeeth.png','2026-03-30 00:23:54','2026-03-30 01:44:48',NULL,'소금 주머니를 차고 소독을 도와주는 듬직한 요정'),(15,3,'샤이닝티스',0,'https://j14b208.p.ssafy.io/teeth-cure/characters/videos/ShiningTeeth.mp4','https://j14b208.p.ssafy.io/teeth-cure/characters/images/ShiningTeeth.png','2026-03-30 00:23:54','2026-03-30 01:44:48',NULL,'거울을 들고 다니며 치아의 광택을 체크하는 요정'),(16,4,'듀이티스',0,'https://j14b208.p.ssafy.io/teeth-cure/characters/videos/DewyTeeth.mp4','https://j14b208.p.ssafy.io/teeth-cure/characters/images/DewyTeeth.png','2026-03-30 00:23:54','2026-03-30 01:44:48',NULL,'입안이 건조하지 않게 촉촉함을 유지'),(17,4,'가드티스',0,'https://j14b208.p.ssafy.io/teeth-cure/characters/videos/GuardTeeth.mp4','https://j14b208.p.ssafy.io/teeth-cure/characters/images/GuardTeeth.png','2026-03-30 00:23:54','2026-03-30 01:44:48',NULL,'운동할 때나 잘 때 이를 보호하는 요정'),(18,4,'룰리티스',0,'https://j14b208.p.ssafy.io/teeth-cure/characters/videos/LullyTeeth.mp4','https://j14b208.p.ssafy.io/teeth-cure/characters/images/LullyTeeth.png','2026-03-30 00:23:54','2026-03-30 01:44:48',NULL,'잠자기 전 양치를 도와주는 밤의 요정'),(19,4,'멜로디스',0,'https://j14b208.p.ssafy.io/teeth-cure/characters/videos/Melodyis.mp4','https://j14b208.p.ssafy.io/teeth-cure/characters/images/Melodyis.png','2026-03-30 00:23:54','2026-03-30 01:44:48',NULL,'3분 양치 시간을 알려주는 노래 요정'),(20,4,'밀키티스',0,'https://j14b208.p.ssafy.io/teeth-cure/characters/videos/MilkyTeeth.mp4','https://j14b208.p.ssafy.io/teeth-cure/characters/images/MilkyTeeth.png','2026-03-30 00:23:54','2026-03-30 01:44:48',NULL,'우유병을 들고 다니며 칼슘을 보충해주는 요정'),(21,5,'브러시티스',0,'https://j14b208.p.ssafy.io/teeth-cure/characters/videos/BrushTeeth.mp4','https://j14b208.p.ssafy.io/teeth-cure/characters/images/BrushTeeth.png','2026-03-30 00:23:54','2026-03-30 01:44:48',NULL,'왕관을 쓴 칫솔 지팡이를 든 요정들의 리더'),(22,5,'코코티스',0,'https://j14b208.p.ssafy.io/teeth-cure/characters/videos/CocoTeeth.mp4','https://j14b208.p.ssafy.io/teeth-cure/characters/images/CocoTeeth.png','2026-03-30 00:23:54','2026-03-30 01:44:48',NULL,'단단한 껍질처럼 치아를 튼튼하게 보호'),(23,5,'글로우티스',0,'https://j14b208.p.ssafy.io/teeth-cure/characters/videos/GlowTeeth.mp4','https://j14b208.p.ssafy.io/teeth-cure/characters/images/GlowTeeth.png','2026-03-30 00:23:54','2026-03-30 01:44:48',NULL,'보이지 않는 플라크를 찾아내는 빛의 요정'),(24,5,'플로시스',0,'https://j14b208.p.ssafy.io/teeth-cure/characters/videos/Plossyis.mp4','https://j14b208.p.ssafy.io/teeth-cure/characters/images/Plossyis.png','2026-03-30 00:23:54','2026-03-30 01:44:48',NULL,'꼼꼼하게 사이사이를 청소하는 치실 요정'),(25,5,'비비티스',0,'https://j14b208.p.ssafy.io/teeth-cure/characters/videos/ViviTeeth.mp4','https://j14b208.p.ssafy.io/teeth-cure/characters/images/ViviTeeth.png','2026-03-30 00:23:54','2026-03-30 01:44:48',NULL,'건강하고 붉은 잇몸을 관리하는 요정');
/*!40000 ALTER TABLE `characters` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `flyway_schema_history`
--

DROP TABLE IF EXISTS `flyway_schema_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `flyway_schema_history` (
  `installed_rank` int NOT NULL,
  `version` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `description` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL,
  `type` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `script` varchar(1000) COLLATE utf8mb4_unicode_ci NOT NULL,
  `checksum` int DEFAULT NULL,
  `installed_by` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `installed_on` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `execution_time` int NOT NULL,
  `success` tinyint(1) NOT NULL,
  PRIMARY KEY (`installed_rank`),
  KEY `flyway_schema_history_s_idx` (`success`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `flyway_schema_history`
--

LOCK TABLES `flyway_schema_history` WRITE;
/*!40000 ALTER TABLE `flyway_schema_history` DISABLE KEYS */;
INSERT INTO `flyway_schema_history` VALUES (1,'1','init','SQL','V1__init.sql',-673005699,'app-user','2026-03-30 00:23:53',301,1),(2,'2','insert default regions and characters','SQL','V2__insert_default_regions_and_characters.sql',-142143789,'app-user','2026-03-30 00:23:53',14,1),(3,'3','update ddl and data delete','SQL','V3__update_ddl_and_data_delete.sql',-480677164,'app-user','2026-03-30 00:23:54',72,1),(4,'4','add current play regions fk to profiles','SQL','V4__add_current_play_regions_fk_to_profiles.sql',-53757801,'app-user','2026-03-30 00:23:54',115,1),(5,'5','update characters and regions','SQL','V5__update_characters_and_regions.sql',1038215464,'app-user','2026-03-30 00:23:54',48,1),(6,'6','testForDummyData','SQL','V6__testForDummyData.sql',-969257852,'app-user','2026-03-30 00:23:54',8,1),(7,'7','update','SQL','V7__update.sql',699177500,'app-user','2026-03-30 00:56:33',80,1),(8,'8','videoUrlUpdate','SQL','V8__videoUrlUpdate.sql',-1055093480,'app-user','2026-03-30 01:44:48',101,1);
/*!40000 ALTER TABLE `flyway_schema_history` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `photos`
--

DROP TABLE IF EXISTS `photos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `photos` (
  `photos_id` bigint NOT NULL AUTO_INCREMENT,
  `photo_url` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `brushing_logs_id` bigint NOT NULL,
  `profiles_id` bigint NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`photos_id`)
) ENGINE=InnoDB AUTO_INCREMENT=25 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `photos`
--

LOCK TABLES `photos` WRITE;
/*!40000 ALTER TABLE `photos` DISABLE KEYS */;
INSERT INTO `photos` VALUES (1,'https://j14b208.p.ssafy.io/teeth-cure/photos/dfc0ae57-236c-4fd3-906f-e470207edec8.jpg',1,35,'2026-03-30 10:00:10','2026-03-30 10:00:10'),(2,'https://j14b208.p.ssafy.io/teeth-cure/photos/25dcfa98-0cdd-49ee-84b1-a443294a3aaa.jpg',2,36,'2026-03-30 10:01:56','2026-03-30 10:01:56'),(3,'https://j14b208.p.ssafy.io/teeth-cure/photos/769c052f-3763-4bbe-82e2-291a341bd249.jpg',3,1,'2026-03-30 10:03:19','2026-03-30 10:03:19'),(4,'https://j14b208.p.ssafy.io/teeth-cure/photos/58f9829f-1762-4efb-bd69-4dcb06aaad77.jpg',4,36,'2026-03-30 10:04:35','2026-03-30 10:04:35'),(5,'https://j14b208.p.ssafy.io/teeth-cure/photos/7f4f56b5-062e-4522-81cd-58f8b124b19e.jpg',5,36,'2026-03-30 10:07:00','2026-03-30 10:07:00'),(6,'https://j14b208.p.ssafy.io/teeth-cure/photos/10f45649-f5f9-4b60-bf72-444e7308f182.jpg',6,36,'2026-03-30 10:11:32','2026-03-30 10:11:32'),(7,'https://j14b208.p.ssafy.io/teeth-cure/photos/f55898da-b146-47a9-af11-cd2f1bde96cb.jpg',8,36,'2026-03-30 10:23:22','2026-03-30 10:23:22'),(8,'https://j14b208.p.ssafy.io/teeth-cure/photos/1e21b65a-5692-4cd9-8254-0b656bd0e76c.jpg',9,36,'2026-03-30 10:27:19','2026-03-30 10:27:19'),(9,'https://j14b208.p.ssafy.io/teeth-cure/photos/dd4aedbb-8330-482e-bc8a-d836022c16fc.jpg',9,36,'2026-03-30 10:27:48','2026-03-30 10:27:48'),(10,'https://j14b208.p.ssafy.io/teeth-cure/photos/02951bb2-a31e-4522-a368-5f329c0e2ac8.jpg',10,36,'2026-03-30 10:33:51','2026-03-30 10:33:51'),(11,'https://j14b208.p.ssafy.io/teeth-cure/photos/75b6d005-fd5c-4939-a453-cf4a18226816.jpg',11,37,'2026-03-30 10:40:25','2026-03-30 10:40:25'),(12,'https://j14b208.p.ssafy.io/teeth-cure/photos/154f3587-f1d7-4340-9c14-70871abaef28.jpg',12,37,'2026-03-30 10:41:45','2026-03-30 10:41:45'),(13,'https://j14b208.p.ssafy.io/teeth-cure/photos/a204f7be-16c7-462c-8322-50a1ea7026e5.jpg',13,37,'2026-03-30 10:43:13','2026-03-30 10:43:13'),(14,'https://j14b208.p.ssafy.io/teeth-cure/photos/db01ca61-cbff-4dd5-be3b-36f93db64249.jpg',13,37,'2026-03-30 10:43:46','2026-03-30 10:43:46'),(15,'https://j14b208.p.ssafy.io/teeth-cure/photos/30ad2856-54b6-4f91-a038-24d7390d61b7.jpg',14,37,'2026-03-30 10:46:31','2026-03-30 10:46:31'),(16,'https://j14b208.p.ssafy.io/teeth-cure/photos/e37d7189-d7db-47f2-ad60-e7299812289b.jpg',14,37,'2026-03-30 10:46:55','2026-03-30 10:46:55'),(17,'https://j14b208.p.ssafy.io/teeth-cure/photos/42ed5ae2-295d-4c98-b69b-f1f4025dc328.jpg',15,37,'2026-03-30 10:48:11','2026-03-30 10:48:11'),(18,'https://j14b208.p.ssafy.io/teeth-cure/photos/8111f9c9-f48e-45a8-8833-a3b0170e0a89.jpg',16,37,'2026-03-30 10:49:38','2026-03-30 10:49:38'),(19,'https://j14b208.p.ssafy.io/teeth-cure/photos/f0cea131-a2a2-4d4e-93c8-eee460afbb28.jpg',17,37,'2026-03-30 10:51:04','2026-03-30 10:51:04'),(20,'https://j14b208.p.ssafy.io/teeth-cure/photos/0c172967-8fec-4173-b40a-589dfbad55ed.jpg',18,37,'2026-03-30 10:52:40','2026-03-30 10:52:40'),(21,'https://j14b208.p.ssafy.io/teeth-cure/photos/2c40e05e-43b0-4ded-bd6a-a82526ce5475.jpg',20,37,'2026-03-30 10:55:57','2026-03-30 10:55:57'),(22,'https://j14b208.p.ssafy.io/teeth-cure/photos/f3bd3b9d-ef2b-4dc7-b8ab-e7fdd2cc1528.jpg',21,37,'2026-03-30 10:57:20','2026-03-30 10:57:20'),(23,'https://j14b208.p.ssafy.io/teeth-cure/photos/5852acea-4595-4d34-a08c-d896f96dcde9.jpg',26,37,'2026-03-30 11:11:31','2026-03-30 11:11:31'),(24,'https://j14b208.p.ssafy.io/teeth-cure/photos/7d635537-620b-4c39-b772-28dc5ed6fd26.jpg',26,37,'2026-03-30 11:11:59','2026-03-30 11:11:59');
/*!40000 ALTER TABLE `photos` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `profile_characters`
--

DROP TABLE IF EXISTS `profile_characters`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `profile_characters` (
  `profile_characters_id` bigint NOT NULL AUTO_INCREMENT,
  `profiles_id` bigint NOT NULL,
  `characters_id` bigint NOT NULL,
  `is_selected` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted_at` datetime DEFAULT NULL,
  PRIMARY KEY (`profile_characters_id`)
) ENGINE=InnoDB AUTO_INCREMENT=30 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `profile_characters`
--

LOCK TABLES `profile_characters` WRITE;
/*!40000 ALTER TABLE `profile_characters` DISABLE KEYS */;
INSERT INTO `profile_characters` VALUES (1,1,1,1,'2026-03-30 00:23:54','2026-03-30 00:23:54',NULL),(2,1,2,0,'2026-03-30 00:23:54','2026-03-30 00:23:54',NULL),(3,1,3,0,'2026-03-30 00:23:54','2026-03-30 00:23:54',NULL),(4,1,4,0,'2026-03-30 00:23:54','2026-03-30 00:23:54',NULL),(5,1,5,0,'2026-03-30 00:23:54','2026-03-30 00:23:54',NULL),(6,1,6,0,'2026-03-30 00:23:54','2026-03-30 00:23:54',NULL),(7,1,7,0,'2026-03-30 00:23:54','2026-03-30 00:23:54',NULL),(8,1,8,0,'2026-03-30 00:23:54','2026-03-30 00:23:54',NULL),(9,1,9,0,'2026-03-30 00:23:54','2026-03-30 00:23:54',NULL),(10,1,10,0,'2026-03-30 00:23:54','2026-03-30 00:23:54',NULL),(11,34,5,1,'2026-03-30 09:57:12','2026-03-30 09:57:12',NULL),(12,35,5,1,'2026-03-30 09:58:34','2026-03-30 09:58:34',NULL),(13,36,5,0,'2026-03-30 10:00:29','2026-03-30 10:05:43',NULL),(14,36,4,0,'2026-03-30 10:01:54','2026-03-30 10:01:54',NULL),(15,1,11,0,'2026-03-30 10:03:19','2026-03-30 10:03:19',NULL),(16,36,3,1,'2026-03-30 10:04:35','2026-03-30 10:05:43',NULL),(17,36,2,0,'2026-03-30 10:07:00','2026-03-30 10:07:00',NULL),(18,36,6,0,'2026-03-30 10:11:32','2026-03-30 10:11:32',NULL),(19,36,1,0,'2026-03-30 10:22:54','2026-03-30 10:22:54',NULL),(20,36,10,0,'2026-03-30 10:27:19','2026-03-30 10:27:19',NULL),(21,37,5,0,'2026-03-30 10:34:53','2026-03-30 11:10:20',NULL),(22,37,6,0,'2026-03-30 10:43:12','2026-03-30 10:43:12',NULL),(23,37,3,0,'2026-03-30 10:46:31','2026-03-30 10:46:31',NULL),(24,37,2,1,'2026-03-30 10:48:11','2026-03-30 11:10:20',NULL),(25,37,4,0,'2026-03-30 10:49:37','2026-03-30 10:49:37',NULL),(26,37,1,0,'2026-03-30 10:51:04','2026-03-30 10:51:04',NULL),(27,37,9,0,'2026-03-30 10:52:40','2026-03-30 10:52:40',NULL),(28,38,5,1,'2026-03-30 11:01:54','2026-03-30 11:01:54',NULL),(29,39,5,1,'2026-03-30 11:23:28','2026-03-30 11:23:28',NULL);
/*!40000 ALTER TABLE `profile_characters` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `profiles`
--

DROP TABLE IF EXISTS `profiles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `profiles` (
  `profiles_id` bigint NOT NULL AUTO_INCREMENT,
  `accounts_id` bigint NOT NULL,
  `name` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL,
  `birth_date` date NOT NULL,
  `last_brushing_at` datetime DEFAULT NULL,
  `is_tutorial_done` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted_at` datetime DEFAULT NULL,
  `current_play_regions_id` bigint NOT NULL DEFAULT '1',
  PRIMARY KEY (`profiles_id`),
  KEY `fk_profiles_current_region` (`current_play_regions_id`),
  CONSTRAINT `fk_profiles_current_region` FOREIGN KEY (`current_play_regions_id`) REFERENCES `regions` (`regions_id`)
) ENGINE=InnoDB AUTO_INCREMENT=40 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `profiles`
--

LOCK TABLES `profiles` WRITE;
/*!40000 ALTER TABLE `profiles` DISABLE KEYS */;
INSERT INTO `profiles` VALUES (1,1,'world_dummy','2018-01-01','2026-03-30 10:16:35',1,'2026-03-30 00:23:54','2026-03-30 01:16:34',NULL,3),(34,4,'성윤','2023-03-06',NULL,0,'2026-03-30 09:57:12','2026-03-30 09:57:12',NULL,1),(35,3,'유저','2026-03-01','2026-03-30 10:00:10',0,'2026-03-30 09:58:34','2026-03-30 01:00:09',NULL,1),(36,5,'가희','2023-01-31','2026-03-30 10:33:51',0,'2026-03-30 10:00:29','2026-03-30 01:33:51',NULL,2),(37,5,'가희','2024-03-21','2026-03-30 10:54:11',0,'2026-03-30 10:34:53','2026-03-30 01:54:10',NULL,2),(38,2,'성윤','2023-03-01',NULL,0,'2026-03-30 11:01:54','2026-03-30 11:01:54',NULL,1),(39,5,'성윤','2023-03-06',NULL,0,'2026-03-30 11:23:28','2026-03-30 11:23:28',NULL,1);
/*!40000 ALTER TABLE `profiles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `regions`
--

DROP TABLE IF EXISTS `regions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `regions` (
  `regions_id` bigint NOT NULL AUTO_INCREMENT,
  `regions_name` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL,
  `total_characters` int NOT NULL,
  `main_story_url` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `order_number` int NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted_at` datetime DEFAULT NULL,
  PRIMARY KEY (`regions_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `regions`
--

LOCK TABLES `regions` WRITE;
/*!40000 ALTER TABLE `regions` DISABLE KEYS */;
INSERT INTO `regions` VALUES (1,'거품 폭포의 숲',6,'https://j14b208.p.ssafy.io/teeth-cure/regions/foam-waterfall-forest.mp4',1,'2026-03-30 00:23:54','2026-03-30 00:23:54',NULL),(2,'달콤상큼 과일 정원',5,'https://j14b208.p.ssafy.io/teeth-cure/regions/sweet-refreshing-fruit-garden.mp4',2,'2026-03-30 00:23:54','2026-03-30 00:23:54',NULL),(3,'반짝반짝 수정 동굴',4,'https://j14b208.p.ssafy.io/teeth-cure/regions/sparkling-crystal-cave.mp4',3,'2026-03-30 00:23:54','2026-03-30 00:23:54',NULL),(4,'고요한 밤의 구름',5,'https://j14b208.p.ssafy.io/teeth-cure/regions/clouds-of-slight-night.mp4',4,'2026-03-30 00:23:54','2026-03-30 00:23:54',NULL),(5,'하이테크 덴탈 시티',5,'https://j14b208.p.ssafy.io/teeth-cure/regions/high-tech-dental-city.mp4',5,'2026-03-30 00:23:54','2026-03-30 00:23:54',NULL);
/*!40000 ALTER TABLE `regions` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-03-30  2:26:23
