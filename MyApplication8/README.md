## Design note and test plan

### Design Note
Theme vs. Style Scoping: The design deliberately separates app-wide themes (Theme.Revision) from component-specific styles (Theme.Revision.Button). Themes define global attributes like colorPrimary and default text appearance, setting a consistent look for the entire application. Styles, conversely, are scoped to specific widgets (e.g., Button). This allows for reusable, consistent component designs (like a standard red button) without modifying or polluting the global theme, ensuring better maintainability and separation of concerns.

Permission Timing: The CALL_PHONE permission is handled at runtime, triggered only when the user initiates the "Dial" action. This "just-in-time" request is crucial for the Android 6.0+ permission model. It provides essential context to the user—they know why the permission is being requested (because they just pressed "Dial")—which increases the likelihood of acceptance. The code first checks for existing permission to avoid redundant prompts.

State Handling Choice (onSaveInstanceState): onSaveInstanceState is used here to preserve transient UI state (the form data). This mechanism is specifically designed to handle data loss during configuration changes (like screen rotation) and unpredictable low-memory process death. While a ViewModel is superior for surviving only configuration changes, onSaveInstanceState provides the fundamental, lightweight Activity lifecycle callback to ensure user input is restored even if the OS completely kills and recreates the app process.


### Test Plan
- Rotation after form fill
When the application is rotated to landscape mode with form filled it restores all the inputs keyed in the text boxes, as shown below
![Rotation after form fill,  landscape mode](./Screenshots/rotation_form_filled.png)

When the device is turned Portrait mode, the details are still the same and restored

![Rotation after form fill, portrait mode](./Screenshots/restored_values_after_rotation.png)


### Denied Permission Path
When a user clicks the Dial button with phone numner textbox filled, it asks for permission to access the Dialler. If access is denied, the phone call won't go through.

![Denied Permission](./Screenshots/denied_permission_path.png)

If permission is granted, the phone call is automatically made, as shown below

![Permission Granted](./Screenshots/accepted_dial_permission.png)


### invalid URL path
If a user enters invalid URL path, the browser shows "This site can't be reached"
![Invalid URL path](./Screenshots/invalid_url.png)


#### first launch with empty state
This is how app appears when it is first launched from clean slate, with no entries in text boxes.
![first launch](./Screenshots/first_launch_with_empty_state.png)


### Input Validation
The app has basic validation: non-empty Name and Phone, Website must look like a URL after optional scheme fix. If user clicks Dial button or Open button, Specific toast messages pop up.

- Empty URL
![Empty URL](./Screenshots/empty_url.png)

- Empty Phone
![Empty Phone](./Screenshots/empty_phone.png)



