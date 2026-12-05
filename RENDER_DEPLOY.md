# Déploiement sur Render - Facturation PME

## 1. Préparer GitHub
- Crée un repo public `facturation-pme`
- Pousse tout le projet (pom.xml + src/)

## 2. Base PostgreSQL sur Render
- New + → PostgreSQL
- Name: facturation-db
- Plan: Free
- Create Database
- Note Internal Database URL

## 3. Web Service
- New + → Web Service → Connect GitHub repo
- Runtime: Java
- Build Command: ./mvnw clean package -DskipTests
  (ou: mvn clean package -DskipTests si pas de wrapper)
- Start Command: java -jar target/facturation-pme-1.0.0.jar
- Plan: Free

## 4. Variables d'environnement
SPRING_DATASOURCE_URL = jdbc:postgresql://HOST:5432/DBNAME
SPRING_DATASOURCE_USERNAME = (user Render)
SPRING_DATASOURCE_PASSWORD = (password Render)

## 5. Deploy
Create Web Service → attendre l'URL https://xxx.onrender.com
Login: admin / admin123
