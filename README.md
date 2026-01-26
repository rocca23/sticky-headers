# Sticky Headers
A Compose implementation of a feature usually seen in chats: sticky headers that transition during scrolling.\
The feature is built by using a `LazyColumn` in reverse layout, tracking its `LazyListState`'s `visibleItemsInfo` 
and then deriving different states to drive the elements involved.\
Check out the code for details and a more in-depth explanation.


Demo:


https://github.com/user-attachments/assets/0dcdc606-53f2-4560-be4b-ccc98ae37bde

