package dev.ssi.two.backend;

import dev.ssi.two.backend.utils.DotEnvUtil;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

@SpringBootApplication
public class BackendApplication {

    @Autowired
    private ApplicationContext applicationContext;

    public static void main(String[] args) {
        DotEnvUtil.loadDotenv();
        SpringApplication.run(BackendApplication.class, args);
    }

    @PostConstruct
    public void printAllBeans() {
//        String[] beanNames = applicationContext.getBeanDefinitionNames();
//        Arrays.sort(beanNames);
//        for (String beanName : beanNames) {
//            System.out.printf("Bean: %s%n", beanName);
//        }
    }

}
