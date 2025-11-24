---
Evaluated team:
 - Ons JARRAYA
 - Yosr BEN ROMDHANE
   
Evaluators: 
 -  Kenza ZRID
 - Ons BAROUDI

# Functionalities
  
## discovery
<!-- Connection and contact discovery phase -->

grade: B

comments: 
Works properly: functionnalities of adding users, multicasting logins, quitting.
Little bug when it comes to not having two users with similar login. Works in the Junit Test
but not when we test it manually.


## Presentation of contacts/error 
<!-- How readable and user friendly is the presented output. -->

grade: A

comments: Easy to read, organized and user-friendly



# Quality

## README
<!-- Presence and completeness of the README -->

grade: A

comments: the README is easy to understand and explains all the main commands, configurations... 


## maven
<!-- Does the project compiles and run based on the `pom.xml` file only. -->

grade: A

comments: the project compiles and runs based on the pom.xml file only.


## tests
<!-- Proportion of the code covered by the tests. Are the tests sensible, correct and well organized -->

grade: A

comments: The unit tests are exhaustive since they cover SystemIntegration, UDPListener, UDPSender and ContactList.
The tests are all correct. 


## repository
<!-- Structure of the git repository (directories, gitignore, presence of undesired files) -->

grade: A

comments: The structure of the git repository is well organised and clear, with the package , the two folders of main and Test. The undesired files are all mentioned in the gitignore. 


## structure
<!-- Structure of the code into sensible and independent packages -->

grade: A

comments: We can observe that each class serves independent functionalities


## reliability
<!-- Thread safety and error handling -->

grade: A

comments: The thread safety and errors are well handled + bonus: using time limits for Threads.


## style
<!-- Variable naming, indentation, comments, ... -->

grade: A

comments: Few but useful comments, good indentation and variable names are consistent.
