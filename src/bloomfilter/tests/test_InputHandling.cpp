#include <gtest/gtest.h>
#include "../headersfiles/FileData.h"
#include "../headersfiles/BloomFilter.h"
#include "../headersfiles/StdHash.h"
#include "../headersfiles/BloomFilterApp.h"
#include <vector>
#include <sstream>
#include <filesystem>

using namespace std;

// Test a valid init line
TEST(TESTBloomFilterApp, validInit) {
    string line = "8 1 2 3";

    FileData fd("data/bloom.dat", "data/urls.txt");
    BloomFilterApp app;
    BloomFilter* filter = new BloomFilter();
    filter->setData(&fd);
    app.setBloomfilter(filter);

    EXPECT_TRUE(app.readInitLine(line));
    EXPECT_EQ(app.getFilter()->getSize(), 8);
    EXPECT_EQ(app.getFilter()->getNumHashFunctions(), 3);
}

// Test line with invalid input followed by valid one
TEST(TESTBloomFilterApp, IgnoreInvalidInit) {
    string invalid = "aaaa";
    string valid = "8 1 2 3";

    FileData fd("data/bloom.dat", "data/urls.txt");
    BloomFilterApp app;
    BloomFilter* filter = new BloomFilter();
    filter->setData(&fd);
    app.setBloomfilter(filter);

    EXPECT_FALSE(app.readInitLine(invalid));
    EXPECT_TRUE(app.readInitLine(valid));
    EXPECT_EQ(app.getFilter()->getSize(), 8);
    EXPECT_EQ(app.getFilter()->getNumHashFunctions(), 3);
}

// Test empty line
TEST(TESTBloomFilterApp, emptyInit) {
    string line = "\n";

    FileData fd("data/bloom.dat", "data/urls.txt");
    BloomFilterApp app;
    BloomFilter* filter = new BloomFilter();
    filter->setData(&fd);
    app.setBloomfilter(filter);

    EXPECT_FALSE(app.readInitLine(line));
}

//test example from excersize definition
TEST(TESTBloomFilterApp,example1test){
    //example1

    FileData fd("data/bitArray.txt", "data/urlList.txt");
    BloomFilterApp app;
    BloomFilter* filter1 = new BloomFilter();
    filter1->setData(&fd);
    app.setBloomfilter(filter1);

    app.readInitLine("a"); //a
    app.readInitLine("8 1 2"); // 8 2 3 
    EXPECT_FALSE(app.getFilter()->mightContain("www.example.com0")); // 2 www.example.com0
    app.getFilter()->updateArray("www.example.com0"); // 1 www.example.com0
    app.getFilter()->getData()->addUrl("www.example.com0");
    EXPECT_TRUE(app.getFilter()->mightContain("www.example.com0"));// 2 www.example.com0
    EXPECT_TRUE(app.getFilter()->getData()->urlExists("www.example.com0"));
    EXPECT_FALSE(app.getFilter()->mightContain("www.example.com1"));// 2 www.example.com1
    EXPECT_TRUE(app.getFilter()->mightContain("www.example.com11"));// 2 www.example.com11
    EXPECT_FALSE(app.getFilter()->getData()->urlExists("www.example.com11"));// 2 www.example.com11

    filesystem::remove("data/bitArray.txt");
    filesystem::remove("data/urlList.txt");
}

//test example from excersize definition
TEST(TESTBloomFilterApp,example2test){
    //example2

    FileData fd("data/bitArray.txt", "data/urlList.txt");
    BloomFilterApp app;
    BloomFilter* filter2 = new BloomFilter();
    filter2->setData(&fd);
    app.setBloomfilter(filter2);

    app.readInitLine("8 1"); // 8 1
    app.getFilter()->updateArray("www.example.com0"); // 1 www.example.com0
    app.getFilter()->getData()->addUrl("www.example.com0");
    EXPECT_TRUE(app.getFilter()->mightContain("www.example.com0"));// 2 www.example.com0
    EXPECT_TRUE(app.getFilter()->getData()->urlExists("www.example.com0"));
    EXPECT_TRUE(app.getFilter()->mightContain("www.example.com1"));// 2 www.example.com1
    EXPECT_FALSE(app.getFilter()->getData()->urlExists("www.example.com1"));
    filesystem::remove("data/bitArray.txt");
    filesystem::remove("data/urlList.txt");
}

//test example from excersize definition
TEST(TESTBloomFilterApp,example3test){
    //example3

    FileData fd("data/bitArray.txt", "data/urlList.txt");
    BloomFilterApp app;
    BloomFilter* filter3 = new BloomFilter();
    filter3->setData(&fd);
    app.setBloomfilter(filter3);

    app.readInitLine("8 2"); // 8 2
    app.getFilter()->updateArray("www.example.com0"); // 1 www.example.com0
    app.getFilter()->getData()->addUrl("www.example.com0");
    EXPECT_TRUE(app.getFilter()->mightContain("www.example.com0"));// 2 www.example.com0
    EXPECT_TRUE(app.getFilter()->getData()->urlExists("www.example.com0"));
    EXPECT_TRUE(app.getFilter()->mightContain("www.example.com4"));// 2 www.example.com4
    EXPECT_FALSE(app.getFilter()->getData()->urlExists("www.example.com4"));
    filesystem::remove("data/bitArray.txt");
    filesystem::remove("data/urlList.txt");
}

//test valid url
TEST(TESTBloomFilterApp, InvalidCharactersInURL) {
    string invalid_url = "www.exa mple.com";  // 
    EXPECT_FALSE(BloomFilterApp::isUrlValid(invalid_url));
}

TEST(TESTBloomFilterApp, PostCommand) {
    FileData fd("data/bitArray.txt", "data/urlList.txt");
    BloomFilterApp app;
    BloomFilter* filter = new BloomFilter();
    filter->setData(&fd);
    app.setBloomfilter(filter);
    app.readInitLine("8 1 2");
    app.initializeCommands();

    string response = app.processRequest("POST www.example.com0");
    EXPECT_EQ(response, "201 Created\n");

    filesystem::remove("data/bitArray.txt");
    filesystem::remove("data/urlList.txt");
}


TEST(TESTBloomFilterApp, GetCommandFound) {
    FileData fd("data/bitArray.txt", "data/urlList.txt");
    BloomFilterApp app;
    BloomFilter* filter = new BloomFilter();
    filter->setData(&fd);
    app.setBloomfilter(filter);
    app.readInitLine("8 1 2");
    app.initializeCommands();

    app.processRequest("POST www.example.com0");
    string response = app.processRequest("GET www.example.com0");
    EXPECT_EQ(response, "200 Ok\n\ntrue true\n");

    filesystem::remove("data/bitArray.txt");
    filesystem::remove("data/urlList.txt");
}

TEST(TESTBloomFilterApp, GetCommandNotFound) {
    FileData fd("data/bitArray.txt", "data/urlList.txt");
    BloomFilterApp app;
    BloomFilter* filter = new BloomFilter();
    filter->setData(&fd);
    app.setBloomfilter(filter);
    app.readInitLine("8 1 2");
    app.initializeCommands();

    string response = app.processRequest("GET www.notadded.com");
    EXPECT_EQ(response, "200 Ok\n\nfalse\n");

    filesystem::remove("data/bitArray.txt");
    filesystem::remove("data/urlList.txt");
}

TEST(TESTBloomFilterApp, DeleteCommandFound) {
    FileData fd("data/bitArray.txt", "data/urlList.txt");
    BloomFilterApp app;
    BloomFilter* filter = new BloomFilter();
    filter->setData(&fd);
    app.setBloomfilter(filter);
    app.readInitLine("8 1 2");
    app.initializeCommands();

    app.processRequest("POST www.example.com0");
    string response = app.processRequest("DELETE www.example.com0");
    EXPECT_EQ(response, "204 No Content\n");

    filesystem::remove("data/bitArray.txt");
    filesystem::remove("data/urlList.txt");
}

TEST(TESTBloomFilterApp, DeleteCommandNotFound) {
    FileData fd("data/bitArray.txt", "data/urlList.txt");
    BloomFilterApp app;
    BloomFilter* filter = new BloomFilter();
    filter->setData(&fd);
    app.setBloomfilter(filter);
    app.readInitLine("8 1 2");
    app.initializeCommands();

    string response = app.processRequest("DELETE www.notadded.com");
    EXPECT_EQ(response, "404 Not Found\n");

    filesystem::remove("data/bitArray.txt");
    filesystem::remove("data/urlList.txt");
}