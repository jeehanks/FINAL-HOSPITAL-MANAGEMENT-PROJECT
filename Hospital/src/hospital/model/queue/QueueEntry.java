package hospital.model.queue;

import hospital.model.appointment.Appointment;
import java.time.LocalDateTime; // to get time now
import java.time.Duration;  // for operations on time

// Owner: M3
public class QueueEntry{
    private final String token;
    private final LocalDateTime checkInTime;    // to calculate wait time
    private final Appointment appointment;
    private final Priority priority;
    private QueueStatus status;

    public QueueEntry(String token, Appointment appointment, Priority priority){
    this.token = token;
    this.appointment = appointment;
    this.priority = priority;
    this.checkInTime = LocalDateTime.now();
    this.status = QueueStatus.WAITING;
    }

    public long getWaitMinutes(){
        // Duration.betweem takes two times and returns the gap between them
        return Duration.between(checkInTime, LocalDateTime.now()).toMinutes();
    }

    public String getToken(){
        return token;
    }

    public LocalDateTime getCheckInTime(){
        return checkInTime;
    }

    public Appointment getAppointment(){
        return appointment;
    }

    public Priority getPriority(){
        return priority;
    }

    public QueueStatus getStatus(){
        return status;
    }

    public void setStatus(QueueStatus status){
        this.status = status;
    }
}
