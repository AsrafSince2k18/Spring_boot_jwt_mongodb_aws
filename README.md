# Spring Boot JWT Authentication with MongoDB & AWS S3

A secure REST API built with **Spring Boot** that implements **JWT Authentication**, **MongoDB**, and **Amazon S3** for cloud-based image storage and management.

## 🚀 Features

* 🔐 User Registration & Login
* 🔑 JWT Authentication & Authorization
* 🍃 MongoDB Database Integration
* ☁️ Upload Images to AWS S3
* 📥 Download Images
* 🗑️ Delete Images from AWS S3
* 📂 RESTful API Design
* ⚠️ Global Exception Handling
* 📦 Clean Layered Architecture

## 🛠️ Tech Stack

* Kotlin
* Spring Boot
* Spring Security
* JWT (JSON Web Token)
* MongoDB
* AWS S3
* Gradle


## ⚙️ Prerequisites

* Java 17+ (or your project version)
* Maven
* MongoDB
* AWS Account with S3 Bucket

## 🔧 Configuration

Configure the following properties in your `application.properties` or `application.yml`:

```properties
spring.data.mongodb.uri=YOUR_MONGODB_URI

aws.accessKey=YOUR_ACCESS_KEY
aws.secretKey=YOUR_SECRET_KEY
aws.region=YOUR_REGION
aws.s3.bucket=YOUR_BUCKET_NAME

jwt.secret=YOUR_SECRET_KEY
jwt.expiration=86400000
```



## 📌 API Features

* Register User
* Login User
* Generate JWT Token
* Upload Image to AWS S3
* Download Image
* Delete Image

## 📚 Learning Objectives

This project demonstrates:

* JWT-based authentication and authorization
* Spring Security integration
* MongoDB CRUD operations
* AWS S3 file storage
* REST API development using Spring Boot
* Clean architecture and best practices

## 🤝 Contributing

Contributions are welcome. Feel free to fork the repository and submit a pull request.

## 📄 License

This project is for learning and educational purposes.
