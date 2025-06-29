#include <gtest/gtest.h>
#include "../headersfiles/FileData.h"
#include <string>
using namespace std;
#include <iostream>
#include <filesystem>

// test if url doesn't exist
TEST(TESTFileData, urlNotExists) {
    // remove before testing
    filesystem::remove("data/urls.txt");
    filesystem::remove("data/bloom.dat");
    FileData fd("data/bloom.dat", "data/urls.txt");
    string notExistUrl = "www.notfound.com";
    EXPECT_FALSE(fd.urlExists(notExistUrl));
    filesystem::remove("data/urls.txt");
    filesystem::remove("data/bloom.dat");
}

// test saving bit array to file
TEST(TESTFileData, savingbitarray) {
    // remove before testing
    filesystem::remove("data/urls.txt");
    filesystem::remove("data/bloom.dat");
    FileData fd("data/bloom.dat", "data/urls.txt");
    int size = 8;
    int array[size] = {0, 0, 0, 0, 0, 0, 0, 1};
    fd.saveBitArray(array, size);
    EXPECT_TRUE(fd.isEqual(array, size));
    filesystem::remove("data/urls.txt");
    filesystem::remove("data/bloom.dat");
}

// test loading bit array from data file
TEST(TESTFileData, loadarrayfromdata) {
    // remove before testing
    filesystem::remove("data/urls.txt");
    filesystem::remove("data/bloom.dat");
    FileData fd("data/bloom.dat", "data/urls.txt");
    int size = 8;
    int saved[size] = {1, 0, 1, 0, 1, 0, 1, 0};
    fd.saveBitArray(saved, size);
    int updatedarray[size] = {0};
    fd.loadBitArray(updatedarray, size);
    for (int i = 0; i < size; ++i) {
        EXPECT_EQ(saved[i], updatedarray[i]);
    }
    filesystem::remove("data/urls.txt");
    filesystem::remove("data/bloom.dat");
}

// test url exists
TEST(TESTFileData, urlExistsAfterAdd) {
    // remove before testing
    filesystem::remove("data/urls.txt");
    filesystem::remove("data/bloom.dat");
    FileData fd("data/bloom.dat", "data/urls.txt");
    string url = "www.example.com";
    fd.addUrl(url);
    EXPECT_TRUE(fd.urlExists(url));
    filesystem::remove("data/urls.txt");
    filesystem::remove("data/bloom.dat");
}

// test lots of addresses add
TEST(TESTFileData, multipleUrls) {
    // remove before testing
    filesystem::remove("data/urls.txt");
    filesystem::remove("data/bloom.dat");
    FileData fd("data/bloom.dat", "data/urls.txt");
    fd.addUrl("www.example1.com");
    fd.addUrl("www.example2.com");
    fd.addUrl("www.example3.com");
    fd.addUrl("www.example4.com");
    EXPECT_TRUE(fd.urlExists("www.example3.com"));
    filesystem::remove("data/urls.txt");
    filesystem::remove("data/bloom.dat");
}

//removeUrl function test
TEST(TESTFileData, removeURLtest) {
    // remove before testing
    filesystem::remove("data/urls.txt");
    filesystem::remove("data/bloom.dat");
    FileData fd("data/bloom.dat", "data/urls.txt");
    fd.addUrl("www.example1.com");
    fd.addUrl("www.example1.com");
    fd.addUrl("www.example1.com");
    fd.addUrl("www.example2.com");
    fd.addUrl("www.example1.com");
    fd.deleteUrl("www.example1.com");
    fd.deleteUrl("www.example2.com");
    fd.deleteUrl("www.example2.com");
    EXPECT_FALSE(fd.urlExists("www.example1.com"));
    EXPECT_FALSE(fd.urlExists("www.example2.com"));
    filesystem::remove("data/urls.txt");
    filesystem::remove("data/bloom.dat");
}

