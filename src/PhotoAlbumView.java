import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.text.SimpleDateFormat;
import javax.imageio.ImageIO;

/**
 * View class for the photo album application.
 * Displays the user interface and updates based on model changes.
 * Part of the MVC pattern implementation.
 */
public class PhotoAlbumView extends JFrame implements ChangeListener {
    private PhotoAlbumModel model;
    private JPanel photoListPanel;
    private JLabel currentPhotoLabel;
    private JScrollPane listScrollPane;
    private SimpleDateFormat dateFormat;

    /**
     * Constructs the PhotoAlbumView with the given model.
     * 
     * @param model the photo album model
     */
    public PhotoAlbumView(PhotoAlbumModel model) {
        this.model = model;
        this.dateFormat = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss");
        model.addChangeListener(this);
        initializeUI();
    }

    /**
     * Initializes the user interface components.
     */
    private void initializeUI() {
        setTitle("Photo Album Manager");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Left panel for photo list
        photoListPanel = new JPanel();
        photoListPanel.setLayout(new BoxLayout(photoListPanel, BoxLayout.Y_AXIS));
        photoListPanel.setBackground(Color.WHITE);
        
        listScrollPane = new JScrollPane(photoListPanel);
        listScrollPane.setPreferredSize(new Dimension(300, 500));
        listScrollPane.setBorder(BorderFactory.createTitledBorder("Photo List"));
        add(listScrollPane, BorderLayout.WEST);

        // Center panel for current photo
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createTitledBorder("Current Photo"));
        currentPhotoLabel = new JLabel("No photos in album", SwingConstants.CENTER);
        currentPhotoLabel.setPreferredSize(new Dimension(500, 400));
        centerPanel.add(currentPhotoLabel, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        setLocationRelativeTo(null);
    }

    /**
     * Updates the display when the model changes.
     * Calls the model's accessor to get updated data and repaints the view.
     * 
     * @param e the change event
     */
    @Override
    public void stateChanged(ChangeEvent e) {
        updatePhotoList();
        updateCurrentPhoto();
        repaint();
    }

    /**
     * Updates the photo list panel with thumbnails and names.
     */
    private void updatePhotoList() {
        photoListPanel.removeAll();
        
        for (Photo photo : model.getPhotos()) {
            JPanel photoItemPanel = new JPanel(new BorderLayout(5, 5));
            photoItemPanel.setMaximumSize(new Dimension(280, 100));
            photoItemPanel.setPreferredSize(new Dimension(280, 100));
            photoItemPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
            photoItemPanel.setBackground(Color.WHITE);

            // Thumbnail
            JLabel thumbnailLabel = createThumbnail(photo, 80, 80);
            photoItemPanel.add(thumbnailLabel, BorderLayout.WEST);

            // Info panel
            JPanel infoPanel = new JPanel();
            infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
            infoPanel.setBackground(Color.WHITE);
            
            JLabel nameLabel = new JLabel(photo.getName());
            nameLabel.setFont(new Font("Arial", Font.BOLD, 12));
            
            JLabel dateLabel = new JLabel(dateFormat.format(photo.getDateAdded()));
            dateLabel.setFont(new Font("Arial", Font.PLAIN, 10));
            
            JLabel sizeLabel = new JLabel(formatFileSize(photo.getFileSize()));
            sizeLabel.setFont(new Font("Arial", Font.PLAIN, 10));
            
            infoPanel.add(nameLabel);
            infoPanel.add(dateLabel);
            infoPanel.add(sizeLabel);
            
            photoItemPanel.add(infoPanel, BorderLayout.CENTER);
            photoListPanel.add(photoItemPanel);
            photoListPanel.add(Box.createVerticalStrut(5));
        }
        
        photoListPanel.revalidate();
    }

    /**
     * Updates the current photo display.
     */
    private void updateCurrentPhoto() {
        Photo currentPhoto = model.getCurrentPhoto();
        if (currentPhoto != null) {
            ImageIcon icon = loadImage(currentPhoto.getFilePath(), 500, 400);
            if (icon != null) {
                currentPhotoLabel.setIcon(icon);
                currentPhotoLabel.setText("");
            } else {
                currentPhotoLabel.setIcon(null);
                currentPhotoLabel.setText("Unable to load: " + currentPhoto.getName());
            }
        } else {
            currentPhotoLabel.setIcon(null);
            currentPhotoLabel.setText("No photos in album");
        }
    }

    /**
     * Creates a thumbnail image for a photo.
     * Maintains aspect ratio to prevent distortion.
     * 
     * @param photo the photo to create a thumbnail for
     * @param maxWidth the maximum thumbnail width
     * @param maxHeight the maximum thumbnail height
     * @return a JLabel containing the thumbnail
     */
    private JLabel createThumbnail(Photo photo, int maxWidth, int maxHeight) {
        ImageIcon icon = loadImage(photo.getFilePath(), maxWidth, maxHeight);
        JLabel label = new JLabel();
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setVerticalAlignment(SwingConstants.CENTER);
        
        if (icon != null) {
            label.setIcon(icon);
        } else {
            label.setText("N/A");
        }
        
        label.setPreferredSize(new Dimension(maxWidth, maxHeight));
        return label;
    }

    /**
     * Loads and scales an image from a file path.
     * Handles EXIF orientation to display images correctly.
     * Maintains aspect ratio to prevent stretching.
     * 
     * @param filePath the path to the image file
     * @param maxWidth the maximum width
     * @param maxHeight the maximum height
     * @return an ImageIcon with the scaled image, or null if loading fails
     */
    private ImageIcon loadImage(String filePath, int maxWidth, int maxHeight) {
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                return null;
            }
            
            // Read the image
            BufferedImage image = ImageIO.read(file);
            if (image == null) {
                return null;
            }
            
            // Try to get EXIF orientation and rotate if needed
            int orientation = getExifOrientation(file);
            if (orientation > 1) {
                image = rotateImageByOrientation(image, orientation);
            }
            
            // Calculate dimensions maintaining aspect ratio
            int imgWidth = image.getWidth();
            int imgHeight = image.getHeight();
            
            double widthRatio = (double) maxWidth / imgWidth;
            double heightRatio = (double) maxHeight / imgHeight;
            double ratio = Math.min(widthRatio, heightRatio);
            
            int scaledWidth = (int) (imgWidth * ratio);
            int scaledHeight = (int) (imgHeight * ratio);
            
            // Scale the image maintaining aspect ratio
            Image scaledImage = image.getScaledInstance(scaledWidth, scaledHeight, Image.SCALE_SMOOTH);
            
            // Convert to BufferedImage
            BufferedImage bufferedScaled = new BufferedImage(scaledWidth, scaledHeight, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = bufferedScaled.createGraphics();
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2d.drawImage(scaledImage, 0, 0, null);
            g2d.dispose();
            
            return new ImageIcon(bufferedScaled);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Reads EXIF orientation from JPEG file.
     * 
     * @param file the image file
     * @return orientation value (1-8), or 1 if not found
     */
    private int getExifOrientation(File file) {
        try (FileInputStream fis = new FileInputStream(file)) {
            // Check if it's a JPEG file
            byte[] header = new byte[2];
            if (fis.read(header) != 2 || header[0] != (byte)0xFF || header[1] != (byte)0xD8) {
                return 1; // Not a JPEG
            }
            
            // Read through JPEG segments
            while (true) {
                // Read segment marker
                int marker1 = fis.read();
                int marker2 = fis.read();
                
                if (marker1 == -1 || marker2 == -1) {
                    break;
                }
                
                if (marker1 != 0xFF) {
                    break;
                }
                
                // Read segment length
                int len1 = fis.read();
                int len2 = fis.read();
                if (len1 == -1 || len2 == -1) {
                    break;
                }
                
                int length = (len1 << 8) | len2;
                
                // Check if this is an APP1 (EXIF) segment
                if (marker2 == 0xE1) {
                    byte[] exifData = new byte[length - 2];
                    if (fis.read(exifData) != length - 2) {
                        break;
                    }
                    
                    // Check for EXIF header
                    if (exifData.length >= 6 &&
                        exifData[0] == 'E' && exifData[1] == 'x' &&
                        exifData[2] == 'i' && exifData[3] == 'f') {
                        
                        return parseExifOrientation(exifData);
                    }
                } else {
                    // Skip this segment
                    fis.skip(length - 2);
                }
                
                // Stop at Start of Scan
                if (marker2 == 0xDA) {
                    break;
                }
            }
        } catch (Exception e) {
            // If we can't read EXIF, assume no rotation needed
        }
        return 1;
    }
    
    /**
     * Parses EXIF data to find orientation tag.
     * 
     * @param exifData the EXIF data bytes
     * @return orientation value (1-8)
     */
    private int parseExifOrientation(byte[] exifData) {
        try {
            // Skip "Exif\0\0"
            int offset = 6;
            
            // Check byte order
            boolean bigEndian = exifData[offset] == 'M' && exifData[offset + 1] == 'M';
            offset += 2;
            
            // Skip 0x002A
            offset += 2;
            
            // Get IFD0 offset
            int ifd0Offset = readInt(exifData, offset, bigEndian) + 6;
            
            // Read number of directory entries
            int numEntries = readShort(exifData, ifd0Offset, bigEndian);
            offset = ifd0Offset + 2;
            
            // Search for orientation tag (0x0112)
            for (int i = 0; i < numEntries; i++) {
                int tag = readShort(exifData, offset, bigEndian);
                
                if (tag == 0x0112) { // Orientation tag
                    int format = readShort(exifData, offset + 2, bigEndian);
                    int value = readShort(exifData, offset + 8, bigEndian);
                    return value;
                }
                
                offset += 12; // Each entry is 12 bytes
            }
        } catch (Exception e) {
            // Parse error
        }
        return 1;
    }
    
    /**
     * Reads a 16-bit integer from byte array.
     */
    private int readShort(byte[] data, int offset, boolean bigEndian) {
        if (offset + 1 >= data.length) return 0;
        
        if (bigEndian) {
            return ((data[offset] & 0xFF) << 8) | (data[offset + 1] & 0xFF);
        } else {
            return (data[offset] & 0xFF) | ((data[offset + 1] & 0xFF) << 8);
        }
    }
    
    /**
     * Reads a 32-bit integer from byte array.
     */
    private int readInt(byte[] data, int offset, boolean bigEndian) {
        if (offset + 3 >= data.length) return 0;
        
        if (bigEndian) {
            return ((data[offset] & 0xFF) << 24) | 
                   ((data[offset + 1] & 0xFF) << 16) |
                   ((data[offset + 2] & 0xFF) << 8) | 
                   (data[offset + 3] & 0xFF);
        } else {
            return (data[offset] & 0xFF) | 
                   ((data[offset + 1] & 0xFF) << 8) |
                   ((data[offset + 2] & 0xFF) << 16) | 
                   ((data[offset + 3] & 0xFF) << 24);
        }
    }
    
    /**
     * Rotates an image based on EXIF orientation value.
     * 
     * @param img the original image
     * @param orientation the EXIF orientation value (1-8)
     * @return the rotated image
     */
    private BufferedImage rotateImageByOrientation(BufferedImage img, int orientation) {
        int width = img.getWidth();
        int height = img.getHeight();
        BufferedImage rotated;
        AffineTransform transform = new AffineTransform();
        
        switch (orientation) {
            case 1: // Normal
                return img;
                
            case 2: // Flip horizontally
                transform.scale(-1.0, 1.0);
                transform.translate(-width, 0);
                rotated = new BufferedImage(width, height, img.getType());
                break;
                
            case 3: // Rotate 180°
                transform.translate(width, height);
                transform.rotate(Math.PI);
                rotated = new BufferedImage(width, height, img.getType());
                break;
                
            case 4: // Flip vertically
                transform.scale(1.0, -1.0);
                transform.translate(0, -height);
                rotated = new BufferedImage(width, height, img.getType());
                break;
                
            case 5: // Rotate 90° CW and flip
                transform.rotate(Math.PI / 2);
                transform.scale(-1.0, 1.0);
                rotated = new BufferedImage(height, width, img.getType());
                break;
                
            case 6: // Rotate 90° CW
                transform.translate(height, 0);
                transform.rotate(Math.PI / 2);
                rotated = new BufferedImage(height, width, img.getType());
                break;
                
            case 7: // Rotate 270° CW and flip
                transform.scale(-1.0, 1.0);
                transform.translate(-height, 0);
                transform.translate(0, width);
                transform.rotate(3 * Math.PI / 2);
                rotated = new BufferedImage(height, width, img.getType());
                break;
                
            case 8: // Rotate 270° CW
                transform.translate(0, width);
                transform.rotate(3 * Math.PI / 2);
                rotated = new BufferedImage(height, width, img.getType());
                break;
                
            default:
                return img;
        }
        
        AffineTransformOp op = new AffineTransformOp(transform, AffineTransformOp.TYPE_BILINEAR);
        return op.filter(img, rotated);
    }

    /**
     * Formats a file size in bytes to a human-readable string.
     * 
     * @param size the file size in bytes
     * @return a formatted string (e.g., "1.5 MB")
     */
    private String formatFileSize(long size) {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.2f KB", size / 1024.0);
        } else {
            return String.format("%.2f MB", size / (1024.0 * 1024.0));
        }
    }
}