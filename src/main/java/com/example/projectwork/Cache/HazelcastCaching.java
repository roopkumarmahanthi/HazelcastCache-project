package com.example.projectwork.Cache;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.hazelcast.config.Config;
import com.hazelcast.config.MapConfig;
import com.hazelcast.core.Hazelcast;
import com.hazelcast.core.HazelcastInstance;

@Configuration
public class HazelcastCaching {
	    @Bean
	    public HazelcastInstance hazelcastInstance() {

	        MapConfig ordersMap = new MapConfig("employees")
	                .setBackupCount(1)
	                .setTimeToLiveSeconds(3600);

	        Config config = new Config();
	        config.addMapConfig(ordersMap);

	        return Hazelcast.newHazelcastInstance(config);
	    }
	}

