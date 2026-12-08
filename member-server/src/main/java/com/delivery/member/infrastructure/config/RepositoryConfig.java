package com.delivery.member.infrastructure.config;

import com.delivery.member.domain.repository.MemberRepository;
import com.delivery.member.infrastructure.repository.JpaMemberRepository;
import com.delivery.member.infrastructure.repository.MemberRepositoryAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RepositoryConfig {

    @Bean
    public MemberRepository memberRepository(JpaMemberRepository jpaMemberRepository) {
        return new MemberRepositoryAdapter(jpaMemberRepository);
    }
}
