import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Concrete sorting strategy that sorts photos by file size in ascending order.
 * Part of the Strategy pattern implementation.
 */
public class SortBySize implements SortingStrategy {
    
    /**
     * Sorts photos by file size from smallest to largest.
     * 
     * @param photos the list of photos to sort
     * @return a new list of photos sorted by size
     */
    @Override
    public List<Photo> sort(List<Photo> photos) {
        List<Photo> sortedPhotos = new ArrayList<>(photos);
        Collections.sort(sortedPhotos, new Comparator<Photo>() {
            @Override
            public int compare(Photo p1, Photo p2) {
                return Long.compare(p1.getFileSize(), p2.getFileSize());
            }
        });
        return sortedPhotos;
    }
}