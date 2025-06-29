#include <gtest/gtest.h>
#include "../headersfiles/FileData.h"
#include "../headersfiles/BloomFilter.h"
#include "../headersfiles/StdHash.h"
#include "../headersfiles/BloomFilterApp.h"
#include "../headersfiles/PostCommand.h"
#include "../headersfiles/GetCommand.h"
#include "../headersfiles/DeleteCommand.h"
#include <vector>
#include <sstream>
#include <filesystem>

using namespace std;


//Test POST same url
TEST(TESTServerSide, PostSameUrl) {
    //clean up
    filesystem::remove("data/bitArray.txt");
    filesystem::remove("data/urlList.txt");

    FileData fd("data/bitArray.txt", "data/urlList.txt");
    BloomFilterApp app;
    BloomFilter* filter = new BloomFilter();
    filter->setData(&fd);
    app.setBloomfilter(filter);
    app.readInitLine("8 1 2\n");
    app.initializeCommands();

    //add same url
    string response1 = app.processRequest("POST www.example.com0");
    string response2 = app.processRequest("POST www.example.com0");

    //compare response to expected one
    EXPECT_EQ(response1, "201 Created\n");
    EXPECT_EQ(response2, "201 Created\n");

    //clean up
    filesystem::remove("data/bitArray.txt");
    filesystem::remove("data/urlList.txt");

}

//Test post, delete, delete on the same url - should be: 201 Created, 204 No Content, 404 Not Found
TEST(TESTServerSide, PostDeleteDeleteOutput) {
    //clean up
    filesystem::remove("data/bitArray.txt");
    filesystem::remove("data/urlList.txt");

    FileData fd("data/bitArray.txt", "data/urlList.txt");
    BloomFilterApp app;
    BloomFilter* filter = new BloomFilter();
    filter->setData(&fd);
    app.setBloomfilter(filter);
    app.readInitLine("8 1 2\n");
    app.initializeCommands();

    string response1 = app.processRequest("POST www.example.com0");
    EXPECT_EQ(response1, "201 Created\n");

    string response2 = app.processRequest("DELETE www.example.com0");
    EXPECT_EQ(response2, "204 No Content\n");

    string response3 = app.processRequest("DELETE www.example.com0");
    EXPECT_EQ(response3, "404 Not Found\n");

    //clean up
    filesystem::remove("data/bitArray.txt");
    filesystem::remove("data/urlList.txt");

}

//Test get after deleted (200 Ok \n\n false)
TEST(TESTServerSide, GetAfterDeleteOuput) {
    //clean up
    filesystem::remove("data/bitArray.txt");
    filesystem::remove("data/urlList.txt");

    FileData fd("data/bitArray.txt", "data/urlList.txt");
    BloomFilterApp app;
    BloomFilter* filter = new BloomFilter();
    filter->setData(&fd);
    app.setBloomfilter(filter);
    app.readInitLine("8 1 2\n");
    app.initializeCommands();

    string response1 = app.processRequest("POST www.example.com0");
    EXPECT_EQ(response1, "201 Created\n");

    string response2 = app.processRequest("DELETE www.example.com0");
    EXPECT_EQ(response2, "204 No Content\n");

    string response3 = app.processRequest("GET www.example.com0");
    EXPECT_EQ(response3, "200 Ok\n\ntrue false\n");

    //clean up
    filesystem::remove("data/bitArray.txt");
    filesystem::remove("data/urlList.txt");

}

//Test invalid command
TEST(TESTServerSide, InvalidCommandOuput) {
    FileData fd("data/bitArray.txt", "data/urlList.txt");
    BloomFilterApp app;
    BloomFilter* filter = new BloomFilter();
    filter->setData(&fd);
    app.setBloomfilter(filter);
    app.readInitLine("8 1 2\n");
    app.initializeCommands();

    string response;

    //not a valid command
    response = app.processRequest("PUSH www.example.com0");
    EXPECT_EQ(response, "400 Bad Request\n");
    
    response = app.processRequest("UPDATE www.example.com0");
    EXPECT_EQ(response, "400 Bad Request\n");

    //only url
    response = app.processRequest("www.example.com0");
    EXPECT_EQ(response, "400 Bad Request\n");

    //no command
    response = app.processRequest("\n");
    EXPECT_EQ(response, "400 Bad Request\n");

    //lower command
    response = app.processRequest("post www.example.com0");
    EXPECT_EQ(response, "400 Bad Request\n");

    //command without url
    response = app.processRequest("POST\n");
    EXPECT_EQ(response, "400 Bad Request\n");

    response = app.processRequest("DELETE\n");
    EXPECT_EQ(response, "400 Bad Request\n");

    response = app.processRequest("GET\n");
    EXPECT_EQ(response, "400 Bad Request\n");

    //too much args
    response = app.processRequest("POST a b c");
    EXPECT_EQ(response, "400 Bad Request\n");

  
    //clean up
    filesystem::remove("data/bitArray.txt");
    filesystem::remove("data/urlList.txt");

}

