package hospital.model.queue;

// Owner: M3
public enum Priority{
    NORMAL(1), HIGH(2), URGENT(3);

    private final int rank;

    Priority(int rank){
        this.rank = rank;
    }

    public int getRank(){
        return rank;
    }
}
