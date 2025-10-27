import javax.swing.SwingUtilities;

/**
 * Main application class for the Photo Album Manager.
 * Initializes the MVC components and launches the application.
 * To Run: 
 *      javac *.java
 *      java PhotoAlbumApp
 */
public class PhotoAlbumApp {
    
    /**
     * Main method to start the Photo Album Manager application.
     * 
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                // Create the model
                PhotoAlbumModel model = new PhotoAlbumModel();
                
                // Create the view
                PhotoAlbumView view = new PhotoAlbumView(model);
                
                // Create the controller
                PhotoAlbumController controller = new PhotoAlbumController(model, view);
                
                // Display the view
                view.setVisible(true);
            }
        });
    }
}