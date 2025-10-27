/**
 * Interface for iterating through a photo album collection.
 * Part of the Iterator pattern implementation.
 */
public interface AlbumIterator {
    /**
     * Checks if there is a next photo in the collection.
     * 
     * @return true if there is a next photo, false otherwise
     */
    boolean hasNext();
    
    /**
     * Checks if there is a previous photo in the collection.
     * 
     * @return true if there is a previous photo, false otherwise
     */
    boolean hasPrevious();
    
    /**
     * Gets the photo at the current position.
     * 
     * @return the current Photo object
     */
    Photo current();
    
    /**
     * Advances the iterator to the next position and returns that photo.
     * 
     * @return the next Photo object
     */
    Photo next();
    
    /**
     * Moves the iterator to the previous position and returns that photo.
     * 
     * @return the previous Photo object
     */
    Photo previous();
}