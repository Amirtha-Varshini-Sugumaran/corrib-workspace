package ie.liffeylabs.reminders.unit;

import static org.assertj.core.api.Assertions.assertThat;

import ie.liffeylabs.reminders.domain.Appointment;
import ie.liffeylabs.reminders.domain.AppointmentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class AppointmentRepositoryUnitTest {

    @Autowired
    AppointmentRepository repo;

    @Test
    void seedDataIsLoaded() {
        assertThat(repo.count()).isEqualTo(4);
    }

    @Test
    void findsOneClinicInTimeOrder() {
        assertThat(repo.findByClinicIdOrderByApptAt(3L)).extracting(Appointment::getId).containsExactly(1L, 2L);
    }
}
