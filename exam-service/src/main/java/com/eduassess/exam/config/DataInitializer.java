package com.eduassess.exam.config;

import com.eduassess.exam.model.Exam;
import com.eduassess.exam.model.ExamStatus;
import com.eduassess.exam.model.Question;
import com.eduassess.exam.repository.ExamRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ExamRepository examRepository;

    public DataInitializer(ExamRepository examRepository) {
        this.examRepository = examRepository;
    }

    @Override
    public void run(String... args) {
        if (examRepository.count() > 0) {
            return;
        }

        // Exam 1: Distributed Systems & Cloud Microservices
        Exam exam1 = new Exam();
        exam1.setTitle("Distributed Systems & Cloud Microservices Certification");
        exam1.setDescription("Assess your fundamental and advanced knowledge of distributed architectures, service discovery with Eureka, API Gateways, resilience, and horizontal scalability.");
        exam1.setCategory("Cloud & Distributed Systems");
        exam1.setDurationMinutes(15);
        exam1.setTotalMarks(10);
        exam1.setPassingMarks(6);
        exam1.setStatus(ExamStatus.PUBLISHED);
        exam1.setCreatedBy("admin@eduassess.com");
        exam1.setCreatedAt(LocalDateTime.now());

        exam1.addQuestion(new Question(
                "What is the primary role of Netflix Eureka in a microservices ecosystem?",
                "Message Broker and event streaming",
                "Service Registration and Dynamic Discovery",
                "Relational database connection pooling",
                "Distributed cache management",
                "B",
                2,
                "Eureka acts as a service registry where instances register their network locations dynamically."
        ));

        exam1.addQuestion(new Question(
                "Which HTTP header is standard for transmitting JWT Bearer tokens in secure API calls?",
                "Proxy-Authenticate",
                "X-Auth-Credential",
                "Authorization",
                "WWW-Authenticate",
                "C",
                2,
                "JWT tokens are typically passed via the 'Authorization: Bearer <token>' header."
        ));

        exam1.addQuestion(new Question(
                "How does an API Gateway handle extreme concurrent request bursts to prevent downstream service collapse?",
                "By immediately terminating the database",
                "Using Rate Limiting, Load Balancing, and Circuit Breakers",
                "By disabling SSL/TLS encryption",
                "By duplicating threads indefinitely",
                "B",
                2,
                "Gateways use client-side load balancing, token bucket rate limiting, and circuit breaking patterns."
        ));

        exam1.addQuestion(new Question(
                "In CAP theorem, what does a system guarantee if it chooses Consistency and Partition Tolerance (CP)?",
                "Every request receives a response without guarantee of most recent write",
                "Every read receives the most recent write or an error in presence of network partition",
                "The database is completely non-distributed",
                "Latency is guaranteed to be sub-millisecond",
                "B",
                2,
                "A CP system ensures consistent states across partitions, sacrificing availability when synchronization is blocked."
        ));

        exam1.addQuestion(new Question(
                "Which protocol is typically used between high-throughput internal microservices to minimize serialization overhead?",
                "FTP",
                "gRPC / HTTP/2 or REST JSON with Keep-Alive",
                "Telnet",
                "SNMP",
                "B",
                2,
                "gRPC (HTTP/2 binary Protobuf) or optimized REST JSON with persistent connections is standard."
        ));

        examRepository.save(exam1);

        // Exam 2: Java Full-Stack & Spring Boot Engineering
        Exam exam2 = new Exam();
        exam2.setTitle("Spring Boot & Reactive Architecture Assessment");
        exam2.setDescription("Validates expertise in Spring Boot 3, Spring Security 6, JPA performance tuning, and Spring Cloud Gateway reactive pipelines.");
        exam2.setCategory("Backend Engineering");
        exam2.setDurationMinutes(10);
        exam2.setTotalMarks(8);
        exam2.setPassingMarks(4);
        exam2.setStatus(ExamStatus.PUBLISHED);
        exam2.setCreatedBy("admin@eduassess.com");
        exam2.setCreatedAt(LocalDateTime.now());

        exam2.addQuestion(new Question(
                "Which Spring annotation designates an interface as an OpenFeign declarative REST client?",
                "@RestClient",
                "@EnableScheduling",
                "@FeignClient",
                "@ComponentClient",
                "C",
                2,
                "@FeignClient marks an interface for declarative HTTP client generation."
        ));

        exam2.addQuestion(new Question(
                "In Spring Security, what mechanism ensures stateless JWT session management without HTTP session creation?",
                "SessionCreationPolicy.STATELESS",
                "SecurityContextHolder.setNull()",
                "disableAuthentication()",
                "csrf().sessionTimeout(0)",
                "A",
                2,
                "Setting SessionCreationPolicy.STATELESS ensures the application does not create or use HTTP sessions."
        ));

        exam2.addQuestion(new Question(
                "Which underlying reactive engine powers Spring Cloud Gateway 4?",
                "Apache Tomcat Servlets",
                "Project Reactor & Netty",
                "Jetty Blocking I/O",
                "GlassFish",
                "B",
                2,
                "Spring Cloud Gateway is built on Spring WebFlux, Project Reactor, and Netty non-blocking event loop."
        ));

        exam2.addQuestion(new Question(
                "What is the time complexity of looking up a key in a standard Java HashMap in best/average case?",
                "O(n)",
                "O(log n)",
                "O(1)",
                "O(n^2)",
                "C",
                2,
                "HashMap provides O(1) average time complexity for get and put operations via hash buckets."
        ));

        examRepository.save(exam2);
    }
}
