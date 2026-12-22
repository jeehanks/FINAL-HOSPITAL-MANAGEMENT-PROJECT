package hospital.service;

// Owner: M3
public class DashboardStats {

    private final int totalPatients;
    private final int waitingCount;
    private final int completedConsultations;
    private final int lowStockCount;
    private final int todayAppointments;
    private final int cancellations;
    private final double revenueToday;

    public DashboardStats(int totalPatients, int waitingCount, int completedConsultations, int lowStockCount, int todayAppointments, int cancellations, double revenueToday){
        this.totalPatients = totalPatients;
        this.waitingCount = waitingCount;
        this.completedConsultations = completedConsultations;
        this.lowStockCount = lowStockCount;
        this.todayAppointments = todayAppointments;
        this.cancellations = cancellations;
        this.revenueToday = revenueToday;
    }

    public int getTotalPatients(){
        return totalPatients;
    }
    public int getWaitingCount(){
        return waitingCount;
    }
    public int getCompletedConsultations(){
        return completedConsultations;
    }
    public int getLowStockCount(){
        return lowStockCount;
    }
    public int getTodayAppointments(){
        return todayAppointments;
    }
    public int getCancellations(){
        return cancellations;
    }
    public double getRevenueToday(){
        return revenueToday;
    }
}