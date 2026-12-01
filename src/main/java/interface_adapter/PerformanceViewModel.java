package interface_adapter;

import entity.PerformanceStats;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class PerformanceViewModel {

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    private PerformanceStats stats =
            new PerformanceStats(0, 0, 0, 0);

    public PerformanceStats getStats() {
        return stats;
    }

    public void setStats(PerformanceStats newStats) {
        PerformanceStats oldStats = this.stats;
        this.stats = newStats;
        support.firePropertyChange("stats", oldStats, newStats);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
        support.removePropertyChangeListener(listener);
    }
}
