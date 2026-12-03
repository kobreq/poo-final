package br.edu.ifpr.forum.config;

import br.edu.ifpr.forum.model.Category;
import br.edu.ifpr.forum.repository.CategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner addStartingCategories(CategoryRepository categoryRepository) {
        return args -> {
            if (categoryRepository.count() == 0) {
                categoryRepository.saveAll(List.of(
                        new Category("Geral", "geral", "Conversas e assuntos do dia a dia."),
                        new Category("Tecnologia", "tecnologia", "Computadores, programação e tecnologia."),
                        new Category("Estudos", "estudos", "Dúvidas e dicas sobre estudos.")
                ));
            }
        };
    }
}
