import java.util.Date;

/**
 * Represents a photo with metadata including name, file path, date added, and file size.
 * This class is part of the Model in the MVC pattern.
 */
public class Photo {
    private String name;
    private String filePath;
    private Date dateAdded;
    private long fileSize;

    /**
     * Constructs a new Photo with the specified attributes.
     * 
     * @param name the name of the photo
     * @param filePath the file system path to the photo
     * @param dateAdded the date when the photo was added to the album
     * @param fileSize the size of the photo file in bytes
     */
    public Photo(String name, String filePath, Date dateAdded, long fileSize) {
        this.name = name;
        this.filePath = filePath;
        this.dateAdded = dateAdded;
        this.fileSize = fileSize;
    }

    /**
     * Gets the name of the photo.
     * 
     * @return the photo name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the photo.
     * 
     * @param name the new photo name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the file path of the photo.
     * 
     * @return the file path
     */
    public String getFilePath() {
        return filePath;
    }

    /**
     * Sets the file path of the photo.
     * 
     * @param filePath the new file path
     */
    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    /**
     * Gets the date the photo was added.
     * 
     * @return the date added
     */
    public Date getDateAdded() {
        return dateAdded;
    }

    /**
     * Sets the date the photo was added.
     * 
     * @param dateAdded the new date added
     */
    public void setDateAdded(Date dateAdded) {
        this.dateAdded = dateAdded;
    }

    /**
     * Gets the file size of the photo.
     * 
     * @return the file size in bytes
     */
    public long getFileSize() {
        return fileSize;
    }

    /**
     * Sets the file size of the photo.
     * 
     * @param fileSize the new file size in bytes
     */
    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }
}