package hospital.service;

import hospital.Exception.ValidationException;
import hospital.model.appointment.Appointment;
import hospital.model.appointment.AppointmentStatus;
import hospital.model.queue.*;
import hospital.model.person.Doctor;
import java.util.ArrayList;
import java.util.List;

// Owner: M3
public class QueueManagement {
    private final List<QueueEntry> entries = new ArrayList<>();
    // final for a number means the value is locked-
    // -for a list, it means the list itself can still change inside, but it can't point to a new list
    private final List<QueueObserver> observers = new ArrayList<>();
    private int tokenCounter = 0;

    public void addObserver(QueueObserver observer){
        observers.add(observer);
    }

    public void removeObserver(QueueObserver observer){
        observers.remove(observer);
    }

    private void notifyObservers(){
        for(QueueObserver observer : observers){
            observer.onQueueChanged();
        }
    }

    public QueueEntry checkIn(Appointment appointment, Priority priority){
        if(appointment == null || priority == null){
            throw new ValidationException("Appointment and priority are required.");
        }

        for(QueueEntry e : entries){
            if(e.getAppointment() == appointment){
                throw new ValidationException("Patient is already checked in.");
            }
        }

        // checks if its possible to switch app status to checked in
        if(!appointment.convertTo(AppointmentStatus.CHECKED_IN)){
            throw new ValidationException("This appointment can't be checked in.");
        }

        // %03d means print as a number padded with zeros to 3 digits
        String token = String.format("A-%03d", ++tokenCounter);
        QueueEntry entry = new QueueEntry(token, appointment, priority);
        entries.add(entry);
        notifyObservers();
        return entry;
    }

    // gets the queue enteries waiting for teh same doctor (in order)
    // needed for call next
    public List<QueueEntry> getWaiting(Doctor doctor){
        List<QueueEntry> waiting = new ArrayList<>();

        for(QueueEntry e : entries){
            boolean sameDoctor = e.getAppointment().getDoctor().equals(doctor); // equals() checks if it's the same obj
            boolean isWaiting = e.getStatus() == QueueStatus.WAITING;

            if(sameDoctor && isWaiting){
                waiting.add(e);
            }
        }

        // ClassOrObject::methodName is how you pass methods like a param
        // sort() picks two entries from the list, then calls compareEntries(a, b) on its own-
        // -It reads the result (negative, positive, or zero), then It reorders and repeats until the list is sorted
        waiting.sort(this::compareEntries);

        return waiting;
    }

    // helper func, needed to sort waiting list in get waiting
    private int compareEntries(QueueEntry a, QueueEntry b){
        int rankA = a.getPriority().getRank();
        int rankB = b.getPriority().getRank();
        
        //if theyre not same rank
        if(rankA != rankB){
            return rankB - rankA;   // higher rank goes first
        }

        //if theyre the same rank
        return a.getCheckInTime().compareTo(b.getCheckInTime());  // earlier goes first
        //compareTo() decides which obj comes first, neg value means a comes first
    }

    public QueueEntry callNext(Doctor doctor){
        if(doctor == null){
            throw new ValidationException("Doctor is required.");
        }

        List<QueueEntry> waiting = getWaiting(doctor);

        if(waiting.isEmpty()){
            return null;
        }

        // get first entry in waiting list to go next
        QueueEntry next = waiting.get(0);
        next.setStatus(QueueStatus.CALLED);
        notifyObservers();
        return next;
    }

    public void markNoResponse(QueueEntry entry){
        if(entry == null){
            throw new ValidationException("Queue entry is required.");
        }

        if(entry.getStatus() != QueueStatus.CALLED){
            throw new ValidationException("Only a called patient can be marked as no response.");
        }

        entry.setStatus(QueueStatus.NO_RESPONSE);
        notifyObservers();
    }

    public void markInConsultation(QueueEntry entry){
        if(entry == null){
            throw new ValidationException("Queue entry is required.");
        }
        if(entry.getStatus() != QueueStatus.CALLED){
            throw new ValidationException("Only a called patient can enter consultation.");
        }

        entry.setStatus(QueueStatus.IN_CONSULTATION);
        notifyObservers();
    }

    public void remove(QueueEntry entry){
        if(entry == null){
            throw new ValidationException("Queue entry is required.");
        }

        entries.remove(entry);
        notifyObservers();
    }

    public int getWaitingCount(){
        int count = 0;
        for(QueueEntry e : entries){
            if(e.getStatus() == QueueStatus.WAITING){
                count++;
            }
        }
        return count;
    }
}
