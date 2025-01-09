# 4. Working with Apex in VSCode

---

## 1. Setup Salesforce Extension Pack

1. Open **VSCode**
2. Go to **Extensions** view (`Ctrl+Shift+X`)
3. Search for `Salesforce Extension Pack`
4. Click **Install**

## 2. Setup Salesforce CLI

**Download Link:**  
[https://developer.salesforce.com/tools/salesforcecli](https://developer.salesforce.com/tools/salesforcecli)

**Windows Configuration:**  
Add to environment variable `PATH`:  
`C:\your_installation_path\Salesforce\sfcli\bin`

## 3. Authorize Your Organization

1. Open **Command Palette** (`Ctrl+Shift+P`)
2. Type: `SFDX: Authorize an Org`
3. Select organization type:
   - Project default
   - Sandbox
4. Enter a **Project Name** (name is not critical)
5. You will be redirected to browser for login

## 4. Working with the Code

### Project Structure
Translated project classes are located in:  
`{force-app}/main/default/classes/`

### Creating a New Class
1. Right-click on the `classes` folder
2. Select `SFDX: Create apex class`
3. Enter class name in the pop-up dialog

### Syntax Validation
- **No real-time syntax highlighting**
- Errors are only highlighted **after attempting deployment**

### Deployment
1. Right-click on the `classes` folder
2. Select `Deploy this source to Org`
3. Code will upload only after **all errors are corrected**

**Note:** Unit tests are not executed during this process

### Debugging

#### Option 1: Debug Logging

`System.debug('Your debug message');`

#### Option 2: Apex Replay Debugger
1. Open Command Palette (Ctrl+Shift+P)
2. Type: SFDX: launch apex replay debugger  

This approach **imitates** traditional debugging with breakpoints

# 5. Working with Tests

## Running Tests

### From Salesforce Platform
1. Open **Developer Console**
2. Navigate: `Test → New Run`
3. Select tests to execute

### From VSCode
1. Ensure test class is **deployed to server**
2. Use **Run Test** or **Debug Test** buttons above the class declaration

## Important Limitations & Requirements

### API Restrictions
- **Unit tests cannot execute API requests**

### Resource Files
- Must be uploaded **beforehand**
- Access via: `https://your-org-url/lightning/o/ContentDocument/home`  
  *(Replace with your organization URL)*
- File titles must be **unique**
- Access files using the uploaded title as `FilePath`

### Test Coverage Requirement
- **Minimum 75% coverage** required
- **Mandatory** for publishing applications to **AppExchange**
- **Not required** for your own development organization


