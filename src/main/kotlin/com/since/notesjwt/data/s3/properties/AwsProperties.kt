package com.since.notesjwt.data.s3.properties

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component


@Component
@ConfigurationProperties(prefix = "aws.s3")
data class AwsProperties(
    var accessKey:String="",
    var secretKey: String="",
    var bucketName:String="",
    var region:String="",
    var preSignedUrlExpiry:Long=0L

)