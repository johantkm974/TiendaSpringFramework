-- MariaDB dump 10.19  Distrib 10.4.32-MariaDB, for Win64 (AMD64)
--
-- Host: localhost    Database: johandev_mibase
-- ------------------------------------------------------
-- Server version	10.4.32-MariaDB

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `autenticacion`
--

DROP TABLE IF EXISTS `autenticacion`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `autenticacion` (
  `id_auth` int(11) NOT NULL AUTO_INCREMENT,
  `correo` varchar(150) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `ultimo_acceso` datetime(6) DEFAULT NULL,
  `id_usuario` int(11) NOT NULL,
  PRIMARY KEY (`id_auth`),
  UNIQUE KEY `UK759clgfs3q0uhp8eyva0o5dds` (`correo`),
  UNIQUE KEY `UKkvj0k31911r7uybq6mfu7111p` (`id_usuario`),
  CONSTRAINT `FKco8ewswvgf0xjqdyevvovwkto` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id_usuario`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `autenticacion`
--

LOCK TABLES `autenticacion` WRITE;
/*!40000 ALTER TABLE `autenticacion` DISABLE KEYS */;
INSERT INTO `autenticacion` VALUES (1,'admin@ventas.com','$2a$10$nZWV6LAtiIHCzvW6tZAFZ.yrY1U3CX2RkjebqbXdp9o/KG6mqE6cG','2026-12-09 17:20:32.017172',1),(2,'vendedor@ventas.com','$2a$10$pw2CVgVTEXjCgOOlrwOTPejLxP2dPTPnhwOyYJvocz1xblQcWHZu6',NULL,2);
/*!40000 ALTER TABLE `autenticacion` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `banners`
--

DROP TABLE IF EXISTS `banners`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `banners` (
  `id_banner` int(11) NOT NULL AUTO_INCREMENT,
  `activo` varchar(20) NOT NULL,
  `descripcion` text DEFAULT NULL,
  `enlace` varchar(255) DEFAULT NULL,
  `imagen_url` text DEFAULT NULL,
  `orden` int(11) NOT NULL,
  `pagina` varchar(50) NOT NULL,
  `subtitulo` varchar(200) DEFAULT NULL,
  `titulo` varchar(150) NOT NULL,
  PRIMARY KEY (`id_banner`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `banners`
--

LOCK TABLES `banners` WRITE;
/*!40000 ALTER TABLE `banners` DISABLE KEYS */;
INSERT INTO `banners` VALUES (1,'SI','Descubre las mejores GPU para gaming y diseno profesional con precios imbatibles.','productos.html','https://images.unsplash.com/photo-1591488320449-011701bb6704?auto=format&fit=crop&w=1400&q=80',1,'home','Tarjetas Graficas de ultima generacion','Ofertas de temporada'),(2,'SI','Procesadores, memorias y todo lo que necesitas para armar tu equipo ideal.','productos.html','https://images.unsplash.com/photo-1593642632559-0c6d3fc62b89?auto=format&fit=crop&w=1400&q=80',2,'home','Componentes para tu PC gaming','Nuevo'),(3,'SI','Recibe tus pedidos en todo el pais con envio seguro y garantizado.','contactanos.html','https://images.unsplash.com/photo-1518770660439-4636190af475?auto=format&fit=crop&w=1400&q=80',3,'home','Tecnologia a tu puerta','Envio gratis'),(4,'SI','Catalogo activo, carrito mejorado con persistencia y checkout conectado al backend de ventas.','#catalogo','https://images.unsplash.com/photo-1591488320449-011701bb6704?auto=format&fit=crop&w=1400&q=80',1,'tienda','Componentes listos para tu siguiente equipo','Compra online');
/*!40000 ALTER TABLE `banners` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `categorias`
--

DROP TABLE IF EXISTS `categorias`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `categorias` (
  `id_categoria` int(11) NOT NULL AUTO_INCREMENT,
  `descripcion` text DEFAULT NULL,
  `estado` varchar(20) NOT NULL,
  `imagen_url` text DEFAULT NULL,
  `nombre` varchar(100) NOT NULL,
  `orden` int(11) NOT NULL,
  PRIMARY KEY (`id_categoria`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categorias`
--

LOCK TABLES `categorias` WRITE;
/*!40000 ALTER TABLE `categorias` DISABLE KEYS */;
INSERT INTO `categorias` VALUES (1,'GPUs para gaming, diseno y alto rendimiento.','ACTIVO','https://images.unsplash.com/photo-1591488320449-011701bb6704?auto=format&fit=crop&w=600&q=80','Tarjetas graficas',1),(2,'CPUs modernas para equipos de escritorio.','ACTIVO','https://res.cloudinary.com/swdis42s/image/upload/v1796839554/sistema_ventas/xai6ud4e5owdmqm5px6d.jpg','Procesadores',2),(3,'SSD y unidades de alta velocidad.','ACTIVO','https://images.unsplash.com/photo-1597872200969-2b65d56bd16b?auto=format&fit=crop&w=600&q=80','Almacenamiento',3),(4,'Teclados, mouse, audifonos y mas.','ACTIVO','https://images.unsplash.com/photo-1527814050087-3793815479db?auto=format&fit=crop&w=600&q=80','Perifericos',4),(5,'Motherboards, fuentes de poder y gabinetes.','ACTIVO','https://images.unsplash.com/photo-1518770660439-4636190af475?auto=format&fit=crop&w=600&q=80','Componentes',5);
/*!40000 ALTER TABLE `categorias` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cliente_autenticacion`
--

DROP TABLE IF EXISTS `cliente_autenticacion`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `cliente_autenticacion` (
  `id_auth_cliente` int(11) NOT NULL AUTO_INCREMENT,
  `correo` varchar(150) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `ultimo_acceso` datetime(6) DEFAULT NULL,
  `id_cliente` int(11) NOT NULL,
  PRIMARY KEY (`id_auth_cliente`),
  UNIQUE KEY `UKm3e67nm4s4mxdrord3wyl5y9y` (`correo`),
  UNIQUE KEY `UKo85li62hl0y4a3xxmsiq1gptj` (`id_cliente`),
  CONSTRAINT `FK2ram4fp5ntsv47ofa95s6blmj` FOREIGN KEY (`id_cliente`) REFERENCES `clientes` (`id_cliente`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cliente_autenticacion`
--

LOCK TABLES `cliente_autenticacion` WRITE;
/*!40000 ALTER TABLE `cliente_autenticacion` DISABLE KEYS */;
INSERT INTO `cliente_autenticacion` VALUES (1,'cliente@ventas.com','$2a$10$42/62QYAB7BxIgFR4GRqX.STC6eSc1pItIFzzNaWzZ8CiEFj4Lkpq',NULL,1);
/*!40000 ALTER TABLE `cliente_autenticacion` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `clientes`
--

DROP TABLE IF EXISTS `clientes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `clientes` (
  `id_cliente` int(11) NOT NULL AUTO_INCREMENT,
  `apellidos` varchar(100) NOT NULL,
  `correo` varchar(150) NOT NULL,
  `direccion` varchar(255) DEFAULT NULL,
  `estado` varchar(20) NOT NULL,
  `fecha_registro` datetime(6) NOT NULL,
  `nombres` varchar(100) NOT NULL,
  `telefono` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id_cliente`),
  UNIQUE KEY `UK8duxx4vm6d736wokeq3u5skw7` (`correo`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `clientes`
--

LOCK TABLES `clientes` WRITE;
/*!40000 ALTER TABLE `clientes` DISABLE KEYS */;
INSERT INTO `clientes` VALUES (1,'Ramirez','cliente@ventas.com','Av. Los Componentes 245','ACTIVO','2026-12-09 12:48:15.720829','Luis','987654321');
/*!40000 ALTER TABLE `clientes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `contenido_pagina`
--

DROP TABLE IF EXISTS `contenido_pagina`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `contenido_pagina` (
  `id_contenido` int(11) NOT NULL AUTO_INCREMENT,
  `activo` varchar(20) NOT NULL,
  `clave` varchar(100) NOT NULL,
  `imagen_url` text DEFAULT NULL,
  `valor_texto` text DEFAULT NULL,
  `vista` varchar(50) NOT NULL,
  PRIMARY KEY (`id_contenido`),
  UNIQUE KEY `UKgbc9131j2jv4ggc79hmp6t7qp` (`vista`,`clave`)
) ENGINE=InnoDB AUTO_INCREMENT=42 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `contenido_pagina`
--

LOCK TABLES `contenido_pagina` WRITE;
/*!40000 ALTER TABLE `contenido_pagina` DISABLE KEYS */;
INSERT INTO `contenido_pagina` VALUES (1,'SI','titulo_principal',NULL,'Bienvenido a SV Electronicos','home'),(2,'SI','subtitulo_principal',NULL,'Tu tienda de confianza para componentes electronicos','home'),(3,'SI','texto_boton_catalogo',NULL,'Ver catalogo','home'),(4,'SI','seccion_destacados_titulo',NULL,'Productos Destacados','home'),(5,'SI','seccion_destacados_subtitulo',NULL,'Los componentes mas populares de nuestro catalogo','home'),(6,'SI','seccion_razones_titulo',NULL,'Por que elegirnos?','home'),(7,'SI','seccion_razones_subtitulo',NULL,'Somos tu mejor opcion en componentes electronicos','home'),(8,'SI','titulo',NULL,'Iniciar Sesion','login'),(9,'SI','subtitulo',NULL,'Accede a tu cuenta para realizar compras','login'),(10,'SI','texto_boton',NULL,'Iniciar sesion','login'),(11,'SI','titulo',NULL,'Nuestros Productos','productos'),(12,'SI','subtitulo',NULL,'Explora todo nuestro catalogo de componentes','productos'),(13,'SI','texto_boton_comprar',NULL,'Comprar','productos'),(14,'SI','titulo',NULL,'Sobre Nosotros','nosotros'),(15,'SI','subtitulo',NULL,'Somos una empresa peruana dedicada a la venta de componentes electronicos y tecnologicos de alta calidad. Desde nuestros inicios, nos hemos comprometido a ofrecer los mejores productos al mejor precio, con un servicio al cliente excepcional.','nosotros'),(16,'SI','seccion_historia_titulo',NULL,'Nuestra Historia','nosotros'),(17,'SI','mision',NULL,'Ofrecer los mejores componentes electronicos con garantia y soporte.','nosotros'),(18,'SI','vision',NULL,'Ser la tienda de referencia en tecnologia en Peru.','nosotros'),(19,'SI','valores_titulo',NULL,'Valores','nosotros'),(20,'SI','valores_texto',NULL,'Integridad, excelencia, innovacion y compromiso. Estos son los pilares que guian cada una de nuestras acciones y decisiones.','nosotros'),(21,'SI','titulo',NULL,'Contactanos','contactanos'),(22,'SI','subtitulo','https://i.pinimg.com/736x/09/07/0e/09070e59c7380b9a4766ada9e14edc48.jpg','Estamos aqui para ayudarte','contactanos'),(23,'SI','telefono',NULL,'+51 999 888 777','contactanos'),(24,'SI','correo',NULL,'ventas@svelectronicos.com','contactanos'),(25,'SI','direccion',NULL,'Av. Tecnologica 1234, San Isidro','contactanos'),(26,'SI','whatsapp',NULL,'51999888777','contactanos'),(27,'SI','whatsapp_mensaje',NULL,'Hola, quiero informacion de un producto','contactanos'),(28,'SI','facebook',NULL,'https://facebook.com/svelectronicos','contactanos'),(29,'SI','tiktok',NULL,'https://tiktok.com/@svelectronicos','contactanos'),(30,'SI','instagram',NULL,'https://instagram.com/svelectronicos','contactanos'),(31,'SI','titulo_principal',NULL,'Componentes listos para tu siguiente equipo','tienda'),(32,'SI','subtitulo_principal',NULL,'Catalogo activo, carrito mejorado con persistencia y checkout conectado al backend de ventas.','tienda'),(33,'SI','eyebrow',NULL,'Compra online','tienda'),(34,'SI','texto_boton',NULL,'VER CATALOGO','tienda'),(35,'SI','marca_texto',NULL,'Tu tienda de confianza para componentes electronicos. Ofrecemos los mejores productos con garantia y soporte.','footer'),(36,'SI','telefono',NULL,'+51 999 888 777','footer'),(37,'SI','correo',NULL,'ventas@svelectronicos.com','footer'),(38,'SI','direccion',NULL,'Lima, Peru','footer'),(39,'SI','facebook',NULL,'https://facebook.com/svelectronicos','footer'),(40,'SI','tiktok',NULL,'https://tiktok.com/@svelectronicos','footer'),(41,'SI','instagram',NULL,'https://instagram.com/svelectronicos','footer');
/*!40000 ALTER TABLE `contenido_pagina` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `detalles_venta`
--

DROP TABLE IF EXISTS `detalles_venta`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `detalles_venta` (
  `id_detalle` int(11) NOT NULL AUTO_INCREMENT,
  `cantidad` int(11) NOT NULL,
  `precio_unitario` decimal(10,2) NOT NULL,
  `subtotal` decimal(10,2) NOT NULL,
  `id_producto` int(11) NOT NULL,
  `id_venta` int(11) NOT NULL,
  PRIMARY KEY (`id_detalle`),
  KEY `FKkjfngeq4lktx0kji13qwthihk` (`id_producto`),
  KEY `FK2fuu7ebh2xmy22qcxm7vhhmp8` (`id_venta`),
  CONSTRAINT `FK2fuu7ebh2xmy22qcxm7vhhmp8` FOREIGN KEY (`id_venta`) REFERENCES `ventas` (`id_venta`),
  CONSTRAINT `FKkjfngeq4lktx0kji13qwthihk` FOREIGN KEY (`id_producto`) REFERENCES `productos` (`id_producto`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `detalles_venta`
--

LOCK TABLES `detalles_venta` WRITE;
/*!40000 ALTER TABLE `detalles_venta` DISABLE KEYS */;
INSERT INTO `detalles_venta` VALUES (1,2,2899.90,5799.80,1,1);
/*!40000 ALTER TABLE `detalles_venta` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `envios`
--

DROP TABLE IF EXISTS `envios`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `envios` (
  `id_envio` int(11) NOT NULL AUTO_INCREMENT,
  `costo_envio` decimal(10,2) NOT NULL,
  `direccion_entrega` varchar(255) NOT NULL,
  `distrito` varchar(100) NOT NULL,
  `estado_envio` varchar(20) NOT NULL,
  `fecha_despacho` datetime(6) DEFAULT NULL,
  `fecha_entrega` datetime(6) DEFAULT NULL,
  `id_venta` int(11) NOT NULL,
  PRIMARY KEY (`id_envio`),
  UNIQUE KEY `UKwl8yrgq9t3ourge362eisrdh` (`id_venta`),
  CONSTRAINT `FKpqxqhu622fk9ll4hsw3jwq09d` FOREIGN KEY (`id_venta`) REFERENCES `ventas` (`id_venta`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `envios`
--

LOCK TABLES `envios` WRITE;
/*!40000 ALTER TABLE `envios` DISABLE KEYS */;
INSERT INTO `envios` VALUES (1,25.00,'Av. Los Componentes 245','Lima','PREPARACION',NULL,NULL,1);
/*!40000 ALTER TABLE `envios` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pagos`
--

DROP TABLE IF EXISTS `pagos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `pagos` (
  `id_pago` int(11) NOT NULL AUTO_INCREMENT,
  `estado` varchar(30) NOT NULL,
  `external_id` varchar(200) DEFAULT NULL,
  `fecha_confirmacion` datetime(6) DEFAULT NULL,
  `fecha_creacion` datetime(6) NOT NULL,
  `monto` decimal(10,2) NOT NULL,
  `payment_id_mp` varchar(200) DEFAULT NULL,
  `preference_id` varchar(200) DEFAULT NULL,
  `proveedor` varchar(30) NOT NULL,
  `id_venta` int(11) NOT NULL,
  PRIMARY KEY (`id_pago`),
  KEY `FKq10n0catb7x3h57kf0cfiosao` (`id_venta`),
  CONSTRAINT `FKq10n0catb7x3h57kf0cfiosao` FOREIGN KEY (`id_venta`) REFERENCES `ventas` (`id_venta`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pagos`
--

LOCK TABLES `pagos` WRITE;
/*!40000 ALTER TABLE `pagos` DISABLE KEYS */;
/*!40000 ALTER TABLE `pagos` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `productos`
--

DROP TABLE IF EXISTS `productos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `productos` (
  `id_producto` int(11) NOT NULL AUTO_INCREMENT,
  `codigo_sku` varchar(50) NOT NULL,
  `descripcion` text DEFAULT NULL,
  `estado` varchar(20) NOT NULL,
  `fecha_registro` datetime(6) NOT NULL,
  `imagen` varchar(255) DEFAULT NULL,
  `marca` varchar(100) DEFAULT NULL,
  `nombre` varchar(150) NOT NULL,
  `precio` decimal(10,2) NOT NULL,
  `stock` int(11) NOT NULL,
  `id_categoria` int(11) NOT NULL,
  PRIMARY KEY (`id_producto`),
  UNIQUE KEY `UKsx2txb851576mjgrutm44qoms` (`codigo_sku`),
  KEY `FKdtoa37luoxhhvbicrfiu5ygbj` (`id_categoria`),
  CONSTRAINT `FKdtoa37luoxhhvbicrfiu5ygbj` FOREIGN KEY (`id_categoria`) REFERENCES `categorias` (`id_categoria`)
) ENGINE=InnoDB AUTO_INCREMENT=51 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `productos`
--

LOCK TABLES `productos` WRITE;
/*!40000 ALTER TABLE `productos` DISABLE KEYS */;
INSERT INTO `productos` VALUES (1,'RTX5070-001','Tarjeta grafica NVIDIA para gaming en alta resolucion.','ACTIVO','2026-12-09 12:48:15.918220','https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSCuupMwM5ABxf-UP0BhK8e2cpdctK25K5UDBTKdjFT3w&s=10','NVIDIA','RTX 5070 Ti',2899.90,12,1),(2,'RTX5060-001','Tarjeta grafica NVIDIA para gaming 1080p.','ACTIVO','2026-12-09 12:48:15.928205','https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSCuupMwM5ABxf-UP0BhK8e2cpdctK25K5UDBTKdjFT3w&s=10','NVIDIA','RTX 5060',1599.00,20,1),(3,'RTX4060-001','Tarjeta grafica eficiente para gaming y creacion.','ACTIVO','2026-12-09 12:48:15.933938','https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSCuupMwM5ABxf-UP0BhK8e2cpdctK25K5UDBTKdjFT3w&s=10','NVIDIA','RTX 4060',1299.00,25,1),(4,'RX7900-001','Tarjeta grafica AMD de alto rendimiento.','ACTIVO','2026-12-09 12:48:15.949540','https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSCuupMwM5ABxf-UP0BhK8e2cpdctK25K5UDBTKdjFT3w&s=10','AMD','RX 7900 XT',2499.00,10,1),(5,'RX7800-001','Tarjeta grafica AMD para gaming 1440p.','ACTIVO','2026-12-09 12:48:15.959599','https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSCuupMwM5ABxf-UP0BhK8e2cpdctK25K5UDBTKdjFT3w&s=10','AMD','RX 7800 XT',1899.00,15,1),(6,'RX7700-001','Tarjeta grafica AMD para gaming 1080p.','ACTIVO','2026-12-09 12:48:15.973265','https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSCuupMwM5ABxf-UP0BhK8e2cpdctK25K5UDBTKdjFT3w&s=10','AMD','RX 7700 XT',1499.00,18,1),(7,'ARC770-001','Tarjeta grafica Intel para gaming y creacion.','ACTIVO','2026-12-09 12:48:15.974806','https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSCuupMwM5ABxf-UP0BhK8e2cpdctK25K5UDBTKdjFT3w&s=10','Intel','Arc A770',1199.00,12,1),(8,'ARC580-001','Tarjeta grafica Intel para gaming 1080p.','ACTIVO','2026-12-09 12:48:15.990692','https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSCuupMwM5ABxf-UP0BhK8e2cpdctK25K5UDBTKdjFT3w&s=10','Intel','Arc A580',899.00,16,1),(9,'RTX3060-001','Tarjeta grafica NVIDIA popular para gaming.','ACTIVO','2026-12-09 12:48:16.000462','https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSCuupMwM5ABxf-UP0BhK8e2cpdctK25K5UDBTKdjFT3w&s=10','NVIDIA','RTX 3060 12GB',999.00,22,1),(10,'RX6600-001','Tarjeta grafica AMD eficiente para gaming.','ACTIVO','2026-12-09 12:48:16.014416','https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSCuupMwM5ABxf-UP0BhK8e2cpdctK25K5UDBTKdjFT3w&s=10','AMD','RX 6600 XT',799.00,20,1),(11,'RYZEN9700-001','Procesador de alto rendimiento para multitarea y juegos.','ACTIVO','2026-12-09 12:48:16.026072','https://images.unsplash.com/photo-1591799264318-7e6ef8ddb7ea?auto=format&fit=crop&w=900&q=80','AMD','Ryzen 7 9700X',1399.00,18,2),(12,'RYZEN7600-001','Procesador para gaming de gama media.','ACTIVO','2026-12-09 12:48:16.036658','https://images.unsplash.com/photo-1591799264318-7e6ef8ddb7ea?auto=format&fit=crop&w=900&q=80','AMD','Ryzen 5 7600X',899.00,22,2),(13,'RYZEN9900-001','Procesador de alta gama para creadores de contenido.','ACTIVO','2026-12-09 12:48:16.036658','https://images.unsplash.com/photo-1591799264318-7e6ef8ddb7ea?auto=format&fit=crop&w=900&q=80','AMD','Ryzen 9 9900X',1999.00,10,2),(14,'RYZEN5700-001','Procesador eficiente de gama media.','ACTIVO','2026-12-09 12:48:16.054393','https://images.unsplash.com/photo-1591799264318-7e6ef8ddb7ea?auto=format&fit=crop&w=900&q=80','AMD','Ryzen 7 5700X',699.00,25,2),(15,'INTEL14700-001','Procesador Intel de alto rendimiento.','ACTIVO','2026-12-09 12:48:16.060057','https://images.unsplash.com/photo-1591799264318-7e6ef8ddb7ea?auto=format&fit=crop&w=900&q=80','Intel','Intel Core i7-14700K',1799.00,14,2),(16,'INTEL14600-001','Procesador Intel para gaming y productividad.','ACTIVO','2026-12-09 12:48:16.077243','https://images.unsplash.com/photo-1591799264318-7e6ef8ddb7ea?auto=format&fit=crop&w=900&q=80','Intel','Intel Core i5-14600K',1299.00,20,2),(17,'INTEL14900-001','Procesador Intel de gama mas alta.','ACTIVO','2026-12-09 12:48:16.077243','https://images.unsplash.com/photo-1591799264318-7e6ef8ddb7ea?auto=format&fit=crop&w=900&q=80','Intel','Intel Core i9-14900K',2599.00,8,2),(18,'INTEL13600-001','Procesador Intel anterior generacion.','ACTIVO','2026-12-09 12:48:16.095375','https://images.unsplash.com/photo-1591799264318-7e6ef8ddb7ea?auto=format&fit=crop&w=900&q=80','Intel','Intel Core i5-13600K',999.00,18,2),(19,'RYZEN5600-001','Procesador AMD popular para gaming.','ACTIVO','2026-12-09 12:48:16.109123','https://images.unsplash.com/photo-1591799264318-7e6ef8ddb7ea?auto=format&fit=crop&w=900&q=80','AMD','Ryzen 5 5600X',599.00,30,2),(20,'INTEL12400-001','Procesador Intel economico para gaming.','ACTIVO','2026-12-09 12:48:16.109123','https://images.unsplash.com/photo-1591799264318-7e6ef8ddb7ea?auto=format&fit=crop&w=900&q=80','Intel','Intel Core i5-12400F',499.00,28,2),(21,'SSD2TB-001','Unidad NVMe para cargas rapidas y almacenamiento confiable.','ACTIVO','2026-12-09 12:48:16.128157','https://images.unsplash.com/photo-1611174774975-ac13fd4dd3b2?auto=format&fit=crop&w=900&q=80','Kingston','SSD NVMe 2TB',499.90,30,3),(22,'SSD1TB-001','Unidad NVMe para carga rapida.','ACTIVO','2026-12-09 12:48:16.134315','https://images.unsplash.com/photo-1611174774975-ac13fd4dd3b2?auto=format&fit=crop&w=900&q=80','Kingston','SSD NVMe 1TB',299.90,40,3),(23,'SSD500-001','Unidad NVMe economica.','ACTIVO','2026-12-09 12:48:16.153534','https://images.unsplash.com/photo-1611174774975-ac13fd4dd3b2?auto=format&fit=crop&w=900&q=80','Samsung','SSD NVMe 500GB',149.90,50,3),(24,'HDD4TB-001','Disco duro mecanico de alta capacidad.','ACTIVO','2026-12-09 12:48:16.160046','https://images.unsplash.com/photo-1611174774975-ac13fd4dd3b2?auto=format&fit=crop&w=900&q=80','Seagate','HDD 4TB',399.90,20,3),(25,'HDD2TB-001','Disco duro mecanico.','ACTIVO','2026-12-09 12:48:16.174695','https://images.unsplash.com/photo-1611174774975-ac13fd4dd3b2?auto=format&fit=crop&w=900&q=80','Western Digital','HDD 2TB',249.90,25,3),(26,'SSD4TB-001','Unidad SSD de alta capacidad SATA.','ACTIVO','2026-12-09 12:48:16.178807','https://images.unsplash.com/photo-1611174774975-ac13fd4dd3b2?auto=format&fit=crop&w=900&q=80','Samsung','SSD SATA 4TB',799.90,15,3),(27,'SSD2TBQ-001','Unidad NVMe QLC economica.','ACTIVO','2026-12-09 12:48:16.194471','https://images.unsplash.com/photo-1611174774975-ac13fd4dd3b2?auto=format&fit=crop&w=900&q=80','Crucial','SSD NVMe 2TB QLC',349.90,28,3),(28,'SSD1TBS-001','Unidad SSD SATA economica.','ACTIVO','2026-12-09 12:48:16.208437','https://images.unsplash.com/photo-1611174774975-ac13fd4dd3b2?auto=format&fit=crop&w=900&q=80','Kingston','SSD SATA 1TB',179.90,35,3),(29,'SSD8TB-001','Unidad NVMe de maxima capacidad.','ACTIVO','2026-12-09 12:48:16.213842','https://images.unsplash.com/photo-1611174774975-ac13fd4dd3b2?auto=format&fit=crop&w=900&q=80','Samsung','SSD NVMe 8TB',1499.90,8,3),(30,'HDD8TB-001','Disco duro de alta capacidad para servidores.','ACTIVO','2026-12-09 12:48:16.229541','https://images.unsplash.com/photo-1611174774975-ac13fd4dd3b2?auto=format&fit=crop&w=900&q=80','Seagate','HDD 8TB',699.90,12,3),(31,'TECL001','Teclado mecanico switches Cherry MX.','ACTIVO','2026-12-09 12:48:16.245203','https://images.unsplash.com/photo-1541140532154-b024d705b90a?auto=format&fit=crop&w=900&q=80','Logitech','Teclado Mecanico RGB',299.90,30,4),(32,'MOUS001','Mouse optico de alta precision.','ACTIVO','2026-12-09 12:48:16.259321','https://images.unsplash.com/photo-1527864550417-7fd91fc51a46?auto=format&fit=crop&w=900&q=80','Razer','Mouse Gamer 16000 DPI',199.90,35,4),(33,'AUDI001','Audifonos con sonido envolvente.','ACTIVO','2026-12-09 12:48:16.260401','https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=900&q=80','HyperX','Audifonos Gamer 7.1',399.90,20,4),(34,'MONI001','Monitor IPS gaming 2K.','ACTIVO','2026-12-09 12:48:16.274165','https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?auto=format&fit=crop&w=900&q=80','LG','Monitor 27\" 165Hz',1499.90,15,4),(35,'MONI002','Monitor IPS gaming Full HD.','ACTIVO','2026-12-09 12:48:16.280750','https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?auto=format&fit=crop&w=900&q=80','AOC','Monitor 24\" 144Hz',899.90,22,4),(36,'CAM001','Camara web full HD para streaming.','ACTIVO','2026-12-09 12:48:16.295274','https://images.unsplash.com/photo-1587826080692-f439cd0b70da?auto=format&fit=crop&w=900&q=80','Logitech','Webcam 1080p',299.90,18,4),(37,'PAD001','Alfombrilla gamer RGB grande.','ACTIVO','2026-12-09 12:48:16.309808','https://images.unsplash.com/photo-1616353071855-2c043d73a87e?auto=format&fit=crop&w=900&q=80','Corsair','Mousepad XL RGB',149.90,25,4),(38,'SILL001','Silla gamer con soporte lumbar.','ACTIVO','2026-12-09 12:48:16.309808','https://images.unsplash.com/photo-1580480055273-228ff5388ef8?auto=format&fit=crop&w=900&q=80','SecretLab','Silla Gamer Ergonomica',999.90,10,4),(39,'PARL001','Sistema de parlantes con subwoofer.','ACTIVO','2026-12-09 12:48:16.334075','https://images.unsplash.com/photo-1545454675-3531b543be5d?auto=format&fit=crop&w=900&q=80','Logitech','Parlantes 2.1',249.90,20,4),(40,'MICR001','Microfono cardiide para streaming.','ACTIVO','2026-12-09 12:48:16.335537','https://images.unsplash.com/photo-1590602847861-f357a9332bbc?auto=format&fit=crop&w=900&q=80','Blue','Microfono USB',349.90,16,4),(41,'MOTH001','Motherboard AMD B650 ATX.','ACTIVO','2026-12-09 12:48:16.351353','https://images.unsplash.com/photo-1518770660439-4636190af475?auto=format&fit=crop&w=900&q=80','ASUS','Motherboard B650',799.90,15,5),(42,'MOTH002','Motherboard Intel Z790 ATX.','ACTIVO','2026-12-09 12:48:16.360214','https://images.unsplash.com/photo-1518770660439-4636190af475?auto=format&fit=crop&w=900&q=80','MSI','Motherboard Z790',1099.90,12,5),(43,'FUEN001','Fuente de poder modular.','ACTIVO','2026-12-09 12:48:16.376434','https://images.unsplash.com/photo-1587202372775-e229f172b9d7?auto=format&fit=crop&w=900&q=80','Corsair','Fuente 850W 80+ Gold',499.90,20,5),(44,'FUEN002','Fuente de poder no modular.','ACTIVO','2026-12-09 12:48:16.382982','https://images.unsplash.com/photo-1587202372775-e229f172b9d7?auto=format&fit=crop&w=900&q=80','EVGA','Fuente 650W 80+ Bronze',299.90,25,5),(45,'GABI001','Gabinete con panel de vidrio templado.','ACTIVO','2026-12-09 12:48:16.398711','https://images.unsplash.com/photo-1587202372634-32775bdf2bb8?auto=format&fit=crop&w=900&q=80','NZXT','Gabinete ATX',399.90,18,5),(46,'GABI002','Gabinete compacto para builds pequenos.','ACTIVO','2026-12-09 12:48:16.409443','https://images.unsplash.com/photo-1587202372634-32775bdf2bb8?auto=format&fit=crop&w=900&q=80','Fractal','Gabinete Mini ITX',299.90,14,5),(47,'COOL001','Refrigeracion liquida AIO 240mm.','ACTIVO','2026-12-09 12:48:16.418455','https://images.unsplash.com/photo-1587202372553-60f7b5c4c17e?auto=format&fit=crop&w=900&q=80','NZXT','Cooler CPU 240mm',499.90,16,5),(48,'COOL002','Cooler por aire de alto rendimiento.','ACTIVO','2026-12-09 12:48:16.418455','https://images.unsplash.com/photo-1587202372553-60f7b5c4c17e?auto=format&fit=crop&w=900&q=80','Noctua','Cooler CPU Torre',199.90,22,5),(49,'RAM001','Kit de memoria DDR5 32GB 5600MHz.','ACTIVO','2026-12-09 12:48:16.433480','https://images.unsplash.com/photo-1562979314-bee7453e911c?auto=format&fit=crop&w=900&q=80','Corsair','RAM DDR5 32GB',499.90,20,5),(50,'RAM002','Kit de memoria DDR4 16GB 3200MHz.','ACTIVO','2026-12-09 12:48:16.449199','https://images.unsplash.com/photo-1562979314-bee7453e911c?auto=format&fit=crop&w=900&q=80','Kingston','RAM DDR4 16GB',199.90,30,5);
/*!40000 ALTER TABLE `productos` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `promociones`
--

DROP TABLE IF EXISTS `promociones`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `promociones` (
  `id_promocion` int(11) NOT NULL AUTO_INCREMENT,
  `estado` varchar(20) NOT NULL,
  `fecha_fin` datetime(6) DEFAULT NULL,
  `fecha_inicio` datetime(6) DEFAULT NULL,
  `fecha_registro` datetime(6) NOT NULL,
  `id_referencia` int(11) NOT NULL,
  `mensaje` varchar(255) DEFAULT NULL,
  `nombre` varchar(150) DEFAULT NULL,
  `porcentaje` decimal(5,2) NOT NULL,
  `tipo` varchar(20) NOT NULL,
  PRIMARY KEY (`id_promocion`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `promociones`
--

LOCK TABLES `promociones` WRITE;
/*!40000 ALTER TABLE `promociones` DISABLE KEYS */;
INSERT INTO `promociones` VALUES (1,'ACTIVO',NULL,NULL,'2026-12-09 17:09:16.737696',1,'OFERTA -25% solo por hoy','Oferta Flash RTX',25.00,'PRODUCTO');
/*!40000 ALTER TABLE `promociones` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `roles`
--

DROP TABLE IF EXISTS `roles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `roles` (
  `id_rol` int(11) NOT NULL AUTO_INCREMENT,
  `nombre_rol` varchar(50) NOT NULL,
  PRIMARY KEY (`id_rol`),
  UNIQUE KEY `UK7odo9mpa3aq06bh7o6ri3v5ue` (`nombre_rol`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `roles`
--

LOCK TABLES `roles` WRITE;
/*!40000 ALTER TABLE `roles` DISABLE KEYS */;
INSERT INTO `roles` VALUES (1,'ADMIN'),(2,'VENDEDOR');
/*!40000 ALTER TABLE `roles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuarios`
--

DROP TABLE IF EXISTS `usuarios`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `usuarios` (
  `id_usuario` int(11) NOT NULL AUTO_INCREMENT,
  `apellidos` varchar(100) NOT NULL,
  `estado` varchar(20) NOT NULL,
  `fecha_registro` datetime(6) NOT NULL,
  `nombres` varchar(100) NOT NULL,
  `telefono` varchar(20) DEFAULT NULL,
  `id_rol` int(11) NOT NULL,
  PRIMARY KEY (`id_usuario`),
  KEY `FK3kl77pehgupicftwfreqnjkll` (`id_rol`),
  CONSTRAINT `FK3kl77pehgupicftwfreqnjkll` FOREIGN KEY (`id_rol`) REFERENCES `roles` (`id_rol`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuarios`
--

LOCK TABLES `usuarios` WRITE;
/*!40000 ALTER TABLE `usuarios` DISABLE KEYS */;
INSERT INTO `usuarios` VALUES (1,'Sistema','ACTIVO','2026-12-09 12:48:15.460868','Admin','999111222',1),(2,'Vendedora','ACTIVO','2026-12-09 12:48:15.593229','Carla','988777666',2);
/*!40000 ALTER TABLE `usuarios` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ventas`
--

DROP TABLE IF EXISTS `ventas`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `ventas` (
  `id_venta` int(11) NOT NULL AUTO_INCREMENT,
  `estado` varchar(30) NOT NULL,
  `fecha_venta` datetime(6) NOT NULL,
  `total` decimal(10,2) NOT NULL,
  `id_cliente` int(11) NOT NULL,
  `id_vendedor` int(11) DEFAULT NULL,
  PRIMARY KEY (`id_venta`),
  KEY `FKleerof1mym3gc1ah8hsarel3f` (`id_cliente`),
  KEY `FK4eetyxtcnbifl17rwiijdbeyq` (`id_vendedor`),
  CONSTRAINT `FK4eetyxtcnbifl17rwiijdbeyq` FOREIGN KEY (`id_vendedor`) REFERENCES `usuarios` (`id_usuario`),
  CONSTRAINT `FKleerof1mym3gc1ah8hsarel3f` FOREIGN KEY (`id_cliente`) REFERENCES `clientes` (`id_cliente`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ventas`
--

LOCK TABLES `ventas` WRITE;
/*!40000 ALTER TABLE `ventas` DISABLE KEYS */;
INSERT INTO `ventas` VALUES (1,'PAGADA','2026-12-09 12:48:16.475578',5799.80,1,2);
/*!40000 ALTER TABLE `ventas` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-09 17:20:42
