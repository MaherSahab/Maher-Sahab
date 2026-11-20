
package com.mebel.manajemenstokmebel1.config;

import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class SpringConfig {

    private static final ApplicationContext CONTEXT =
            new ClassPathXmlApplicationContext("spring-config.xml");

    public static ApplicationContext getContext() {
        return CONTEXT;
    }
}
