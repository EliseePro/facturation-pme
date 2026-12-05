# Déploiement sur Render - Facturation PME

## 1. Préparer GitHub
- Crée un repo public `facturation-pme`
- Pousse tout le projet (Dockerfile + pom.xml + src/)

## 2. Base PostgreSQL sur Render
- New + → PostgreSQL
- Name: facturation-db
- Plan: Free
- Create Database
- Note les infos de connexion (Host, Database, Username, Password)

## 3. Web Service
- New + → Web Service → Connect GitHub repo
- **Runtime: Docker**
- Plan: Free
- (Laisse Build Command et Start Command vides)

## 4. Variables d'environnement
SPRING_DATASOURCE_URL = jdbc:postgresql://dpg-dc9uoat9el5s73flu6ag-a:5432/facturation-db
SPRING_DATASOURCE_USERNAME = facturation_pme_user
SPRING_DATASOURCE_PASSWORD = g4FRAsC4vh6PRH00ge5TTV9vHkMftNAV

## 5. Deploy
Create Web Service → attendre l'URL https://xxx.onrender.com
Login: admin / admin123
