package com.stackwaze.exercice2.web;

import com.stackwaze.exercice2.batch.SequentialJobConfig;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
@RequestMapping("/jobs")
public class JobController {

    private final JobOperator jobOperator;
    private final Job sequentialJob;
    private final Job chunkJob;

    public JobController(JobOperator jobOperator,
                         @Qualifier("sequentialJob") Job sequentialJob,
                         @Qualifier("chunkJob") Job chunkJob) {
        this.jobOperator = jobOperator;
        this.sequentialJob = sequentialJob;
        this.chunkJob = chunkJob;
    }

    @PostMapping("/sequential")
    public JobResult runSequential() throws Exception {
        return run(sequentialJob);
    }

    @PostMapping("/chunk")
    public JobResult runChunk() throws Exception {
        return run(chunkJob);
    }

    private JobResult run(Job job) throws Exception {
        // Paramètre unique => nouvelle JobInstance à chaque appel (sinon "already complete").
        JobParameters params = new JobParametersBuilder()
                .addLong("run.id", System.currentTimeMillis())
                .toJobParameters();

        JobExecution execution = jobOperator.start(job, params);

        long read = 0, write = 0, filter = 0, transactions = 0;
        for (StepExecution step : execution.getStepExecutions()) {
            read += step.getReadCount();
            write += step.getWriteCount();
            filter += step.getFilterCount();
            transactions += step.getExecutionContext().containsKey(SequentialJobConfig.TRANSACTIONS_KEY)
                    ? step.getExecutionContext().getLong(SequentialJobConfig.TRANSACTIONS_KEY)
                    : step.getCommitCount();
        }
        long durationMs = execution.getStartTime() != null && execution.getEndTime() != null
                ? Duration.between(execution.getStartTime(), execution.getEndTime()).toMillis()
                : -1;

        return new JobResult(job.getName(), execution.getStatus().name(), read, write, filter,
                transactions, durationMs,
                execution.getAllFailureExceptions().stream().map(Throwable::toString).toList());
    }
}
