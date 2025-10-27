import java.util.ArrayList;
import java.util.List;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 * Model class for the photo album application.
 * Manages the collection of photos and notifies observers of changes.
 * Part of the MVC pattern implementation.
 */
public class PhotoAlbumModel {
    private List<Photo> photos;
    private List<ChangeListener> listeners;
    private SortingStrategy currentStrategy;
    private ConcreteAlbumIterator iterator;

    /**
     * Constructs a new PhotoAlbumModel with an empty photo collection.
     * Default sorting is by date.
     */
    public PhotoAlbumModel() {
        this.photos = new ArrayList<>();
        this.listeners = new ArrayList<>();
        this.currentStrategy = new SortByDate();
        this.iterator = new ConcreteAlbumIterator(photos);
    }

    /**
     * Adds a photo to the album and notifies listeners.
     * After adding, the photos are re-sorted using the current strategy.
     * 
     * @param photo the photo to add
     */
    public void addPhoto(Photo photo) {
        photos.add(photo);
        applySorting();
        notifyListeners();
    }

    /**
     * Deletes a photo from the album by name and notifies listeners.
     * 
     * @param name the name of the photo to delete
     * @return true if the photo was found and deleted, false otherwise
     */
    public boolean deletePhoto(String name) {
        boolean removed = photos.removeIf(photo -> photo.getName().equals(name));
        if (removed) {
            iterator = new ConcreteAlbumIterator(photos);
            notifyListeners();
        }
        return removed;
    }

    /**
     * Gets the list of all photos in the album.
     * 
     * @return the list of photos
     */
    public List<Photo> getPhotos() {
        return photos;
    }

    /**
     * Sets the sorting strategy and applies it to the photo collection.
     * 
     * @param strategy the sorting strategy to use
     */
    public void setSortingStrategy(SortingStrategy strategy) {
        this.currentStrategy = strategy;
        applySorting();
        notifyListeners();
    }

    /**
     * Applies the current sorting strategy to the photo collection.
     */
    private void applySorting() {
        if (currentStrategy != null && !photos.isEmpty()) {
            photos = currentStrategy.sort(photos);
            iterator = new ConcreteAlbumIterator(photos);
        }
    }

    /**
     * Gets the iterator for traversing the photo collection.
     * 
     * @return the album iterator
     */
    public ConcreteAlbumIterator getIterator() {
        return iterator;
    }

    /**
     * Gets the current photo from the iterator.
     * 
     * @return the current photo, or null if the album is empty
     */
    public Photo getCurrentPhoto() {
        return iterator.current();
    }

    /**
     * Advances to the next photo in the collection.
     * 
     * @return the next photo
     */
    public Photo nextPhoto() {
        Photo photo = iterator.next();
        notifyListeners();
        return photo;
    }

    /**
     * Moves to the previous photo in the collection.
     * 
     * @return the previous photo
     */
    public Photo previousPhoto() {
        Photo photo = iterator.previous();
        notifyListeners();
        return photo;
    }

    /**
     * Checks if there is a next photo available.
     * 
     * @return true if there is a next photo
     */
    public boolean hasNext() {
        return iterator.hasNext();
    }

    /**
     * Checks if there is a previous photo available.
     * 
     * @return true if there is a previous photo
     */
    public boolean hasPrevious() {
        return iterator.hasPrevious();
    }

    /**
     * Checks if the album is empty.
     * 
     * @return true if the album has no photos
     */
    public boolean isEmpty() {
        return photos.isEmpty();
    }

    /**
     * Adds a change listener to be notified of model changes.
     * 
     * @param listener the listener to add
     */
    public void addChangeListener(ChangeListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all registered listeners of a change in the model.
     */
    private void notifyListeners() {
        ChangeEvent event = new ChangeEvent(this);
        for (ChangeListener listener : listeners) {
            listener.stateChanged(event);
        }
    }
}