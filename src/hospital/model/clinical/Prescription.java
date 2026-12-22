package hospital.model.clinical;

import hospital.Exception.ValidationException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

// Owner: M3
public class Prescription implements Serializable{
    private final String id;
    private final List<PrescriptionItem> items = new ArrayList<>();
    private PrescriptionStatus status;

    public Prescription(String id){
        if(id == null || id.isBlank()){
            throw new ValidationException("Prescription id is required.");
        }
        this.id = id;
        this.status = PrescriptionStatus.PENDING;
    }

    public void addItem(PrescriptionItem item){
        if(item == null){
            throw new ValidationException("Prescription item is required.");
        }
        if(status != PrescriptionStatus.PENDING){
            throw new ValidationException("Can't add items to a processed prescription.");
        }
        items.add(item);
    }

    public String getId(){
        return id;
    }

    public PrescriptionStatus getStatus(){
        return status;
    }

    public List<PrescriptionItem> getItems(){
        // we return a copy instead of the actual list bc-
        // -unlike other types, lists are mutable, they can be changed after creation
        return new ArrayList<>(items);
    }

    public void setStatus(PrescriptionStatus status){
        if(status == null){
            throw new ValidationException("Status is required.");
        }
        this.status = status;
    }
}
