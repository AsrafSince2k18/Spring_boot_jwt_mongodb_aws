package com.since.notesjwt.presentance.error_handler.aws

class S3UploadException(val msg:String): RuntimeException(msg)
class S3DeleteException(val msg:String): RuntimeException(msg)
class S3GetException(val msg:String): RuntimeException(msg)
class S3MaxFileSizeException(val msg:String): RuntimeException(msg)
class S3EmptyException(val msg:String): RuntimeException(msg)
class S3InvalidContentTypeException(val msg:String): RuntimeException(msg)