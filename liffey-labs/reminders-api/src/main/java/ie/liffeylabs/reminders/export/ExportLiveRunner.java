package ie.liffeylabs.reminders.export;

import ie.liffeylabs.reminders.domain.AppointmentRepository;
import java.net.URI;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

/** Runs the LL-70 export against LocalStack (local AWS from ./corrib up). Start: ./corrib live LL-70 */
@Component
@Profile("export-live")
public class ExportLiveRunner implements CommandLineRunner {

    private final ExportService exports;
    private final AppointmentRepository repo;
    private final String bucket;

    public ExportLiveRunner(ExportService exports, AppointmentRepository repo,
                            @Value("${liffey.export-bucket}") String bucket) {
        this.exports = exports;
        this.repo = repo;
        this.bucket = bucket;
    }

    @Override
    public void run(String... args) {
        String endpoint = System.getenv().getOrDefault("AWS_ENDPOINT_URL", "http://localhost:4566");
        try (S3Client s3 = S3Client.builder()
                .endpointOverride(URI.create(endpoint))
                .region(Region.EU_WEST_1)
                .forcePathStyle(true)
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create("test", "test")))
                .build()) {
            if (s3.listBuckets().buckets().stream().noneMatch(b -> b.name().equals(bucket))) {
                s3.createBucket(b -> b.bucket(bucket));
            }
            String key = exports.exportAppointments(s3, bucket, 3, repo.findAll(), LocalDate.now());
            System.out.println("Uploaded s3://" + bucket + "/" + key);
            System.out.println("Check it yourself:  aws --endpoint-url " + endpoint + " s3 ls s3://" + bucket + " --recursive");
        }
    }
}
