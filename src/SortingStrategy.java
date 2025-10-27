import java.util.List;

/**
 * Interface for photo sorting strategies.
 * Part of the Strategy pattern implementation.
 */
public interface SortingStrategy {
    /**
     * Sorts the list of photos according to a specific strategy.
     * 
     * @param photos the list of photos to sort
     * @return the sorted list of photos
     */
    List<Photo> sort(List<Photo> photos);
}