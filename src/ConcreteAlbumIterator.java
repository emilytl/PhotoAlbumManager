import java.util.List;

/**
 * Concrete implementation of the AlbumIterator interface.
 * Provides iteration capabilities over a list of photos.
 */
public class ConcreteAlbumIterator implements AlbumIterator {
    private List<Photo> photos;
    private int currentIndex;

    /**
     * Constructs a ConcreteAlbumIterator for the given photo list.
     * 
     * @param photos the list of photos to iterate over
     */
    public ConcreteAlbumIterator(List<Photo> photos) {
        this.photos = photos;
        this.currentIndex = 0;
    }

    /**
     * Checks if there is a next photo in the collection.
     * 
     * @return true if current index is less than the last valid index
     */
    @Override
    public boolean hasNext() {
        return photos != null && !photos.isEmpty() && currentIndex < photos.size() - 1;
    }

    /**
     * Checks if there is a previous photo in the collection.
     * 
     * @return true if current index is greater than 0
     */
    @Override
    public boolean hasPrevious() {
        return photos != null && !photos.isEmpty() && currentIndex > 0;
    }

    /**
     * Gets the photo at the current position.
     * 
     * @return the current Photo object, or null if the collection is empty
     */
    @Override
    public Photo current() {
        if (photos == null || photos.isEmpty()) {
            return null;
        }
        if (currentIndex < 0 || currentIndex >= photos.size()) {
            currentIndex = 0;
        }
        return photos.get(currentIndex);
    }

    /**
     * Advances the iterator to the next position and returns that photo.
     * 
     * @return the next Photo object
     */
    @Override
    public Photo next() {
        if (hasNext()) {
            currentIndex++;
        }
        return current();
    }

    /**
     * Moves the iterator to the previous position and returns that photo.
     * 
     * @return the previous Photo object
     */
    @Override
    public Photo previous() {
        if (hasPrevious()) {
            currentIndex--;
        }
        return current();
    }

    /**
     * Resets the iterator to the first position.
     */
    public void reset() {
        currentIndex = 0;
    }
}