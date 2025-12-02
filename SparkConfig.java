package com.example.dataquality.config;

import org.apache.spark.SparkConf;
import org.apache.spark.sql.SparkSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SparkConfig {

    @Value("${data-quality.spark.app-name:DataQualityPlatform}")
    private String appName;

    @Value("${data-quality.spark.master:local[*]}")
    private String master;

    @Value("${data-quality.spark.warehouse-dir:file:///tmp/spark-warehouse}")
    private String warehouseDir;

    @Bean
    public SparkSession sparkSession() {
        SparkConf conf = new SparkConf()
                .setAppName(appName)
                .setMaster(master)
                .set("spark.sql.adaptive.enabled", "true")
                .set("spark.sql.adaptive.coalescePartitions.enabled", "true")
                .set("spark.serializer", "org.apache.spark.serializer.KryoSerializer")
                .set("spark.sql.warehouse.dir", warehouseDir)
                .set("spark.driver.host", "localhost")
                .set("spark.ui.enabled", "false")
                .set("spark.sql.streaming.metricsEnabled", "false");

        return SparkSession.builder()
                .config(conf)
                .getOrCreate();
    }
}
