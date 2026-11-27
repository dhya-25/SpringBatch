package com.stackwaze.exercice2.batch;

import com.stackwaze.exercice2.dbnomics.DbnomicsClient;
import com.stackwaze.exercice2.dbnomics.RawObservation;
import com.stackwaze.exercice2.model.UnemploymentRate;
import com.stackwaze.exercice2.transform.ObservationTransformer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;

/**
 * Mode SÉQUENTIEL : un unique Tasklet qui fait tout "à la main", un élément à la fois.
 * Pour chaque observation : transformer → insérer → committer (une transaction par ligne).
 */
@Slf4j
@Configuration
public class SequentialJobConfig {

    public static final String MODE = "SEQUENTIAL";
    /** Clé du contexte d'exécution où l'on note le nombre de transactions réellement committées. */
    public static final String TRANSACTIONS_KEY = "transactions";

    @Bean
    public Job sequentialJob(JobRepository jobRepository, Step sequentialStep) {
        return new JobBuilder("sequentialJob", jobRepository)
                .start(sequentialStep)
                .build();
    }

    @Bean
    public Step sequentialStep(JobRepository jobRepository, PlatformTransactionManager transactionManager,
                               Tasklet sequentialTasklet) {
        return new StepBuilder("sequentialStep", jobRepository)
                .tasklet(sequentialTasklet, transactionManager)
                .build();
    }

    @Bean
    public Tasklet sequentialTasklet(DbnomicsClient client, ObservationTransformer transformer,
                                     UnemploymentRateRepository repository,
                                     PlatformTransactionManager transactionManager) {
        // REQUIRES_NEW : chaque insert est committé indépendamment de la transaction du step.
        TransactionTemplate perItemTx = new TransactionTemplate(transactionManager);
        perItemTx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);

        return (contribution, chunkContext) -> {
            long start = System.currentTimeMillis();
            List<RawObservation> observations = client.fetchObservations();
            long transactions = 0;

            for (RawObservation observation : observations) {
                contribution.incrementReadCount();
                UnemploymentRate row = transformer.transform(observation, MODE);
                if (row == null) {
                    contribution.incrementFilterCount(1);
                    continue;
                }
                perItemTx.executeWithoutResult(status -> repository.insert(row));
                contribution.incrementWriteCount(1);
                transactions++;
            }

            contribution.getStepExecution().getExecutionContext().putLong(TRANSACTIONS_KEY, transactions);
            log.info("[SEQUENTIAL] {} lignes insérées en {} transactions, {} ms",
                    transactions, transactions, System.currentTimeMillis() - start);
            return RepeatStatus.FINISHED;
        };
    }
}
