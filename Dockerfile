FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
COPY . .
RUN javac -encoding UTF-8 Homepage.java
CMD ["java", "Homepage"]
