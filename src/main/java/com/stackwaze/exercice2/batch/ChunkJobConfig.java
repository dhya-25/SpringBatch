package com.stackwaze.exercice2.batch;

import com.stackwaze.exercice2.dbnomics.DbnomicsClient;
import com.stackwaze.exercice2.dbnomics.RawObservation;
import com.stackwaze.exercice2.model.UnemploymentRate;
import com.stackwaze.exercice2.transform.ObservationTransformer;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.infrastructure.item.support.ListItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

/**
 * Mode CHUNK : Spring Batch lit les éléments un par un, les transforme, puis les écrit
 * par paquets de CHUNK_SIZE dans une seule transaction (et un seul batch JDBC).
 */
@Configuration
public class ChunkJobConfig {

    public static final String MODE = "CHUNK";
    public static final int CHUNK_SIZE = 100;

    @Bean
    public Job chunkJob(JobRepository jobRepository, Step chunkStep) {
        return new JobBuilder("chunkJob", jobRepository)
                .start(chunkStep)
                .build();
    }

    @Bean
    public Step chunkStep(JobRepository jobRepository, PlatformTransactionManager transactionManager,
                          ItemReader<RawObservation> chunkReader,
                          ItemProcessor<RawObservation, UnemploymentRate> chunkProcessor,
                          JdbcBatchItemWriter<UnemploymentRate> chunkWriter) {
        return new StepBuilder("chunkStep", jobRepository)
                .<RawObservation, UnemploymentRate>chunk(CHUNK_SIZE)
                .transactionManager(transactionManager)
                .reader(chunkReader)
                .processor(chunkProcessor)
                .writer(chunkWriter)
                .build();
    }

    /** @StepScope : un nouveau reader (et donc un nouvel appel à DBnomics) à chaque exécution. */
    @Bean
    @StepScope
    public ListItemReader<RawObservation> chunkReader(DbnomicsClient client) {
        return new ListItemReader<>(client.fetchObservations());
    }

    /** Renvoyer null depuis un processor = l'élément est filtré (compté dans filterCount). */
    @Bean
    public ItemProcessor<RawObservation, UnemploymentRate> chunkProcessor(ObservationTransformer transformer) {
        return observation -> transformer.transform(observation, MODE);
    }

    @Bean
    public JdbcBatchItemWriter<UnemploymentRate> chunkWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<UnemploymentRate>()
                .dataSource(dataSource)
                .sql(UnemploymentRateRepository.INSERT_SQL)
                .beanMapped()
                .build();
    }
}
