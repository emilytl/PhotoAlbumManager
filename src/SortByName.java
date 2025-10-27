import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Concrete sorting strategy that sorts photos by name in ascending order.
 * Part of the Strategy pattern implementation.
 */
public class SortByName implements SortingStrategy {
    
    /**
     * Sorts photos alphabetically by name.
     * 
     * @param photos the list of photos to sort
     * @return a new list of photos sorted by name
     */
    @Override
    public List<Photo> sort(List<Photo> photos) {
        List<Photo> sortedPhotos = new ArrayList<>(photos);
        Collections.sort(sortedPhotos, new Comparator<Photo>() {
            @Override
            public int compare(Photo p1, Photo p2) {
                return p1.getName().compareToIgnoreCase(p2.getName());
            }
        });
        return sortedPhotos;
    }
}