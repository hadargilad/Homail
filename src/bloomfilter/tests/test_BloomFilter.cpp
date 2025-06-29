#include <gtest/gtest.h>
#include "../headersfiles/FileData.h"
#include "../headersfiles/BloomFilter.h"
#include "../headersfiles/StdHash.h"
#include <filesystem>
#include <vector> 

using namespace std;

// result consistency after saving and reloading the bit array
TEST(TESTFileData, ResultsOfMightContainRemainTheSame) {
    filesystem::remove("data/urls.txt");
    filesystem::remove("data/bloom.dat");

    int size = 8;
    StdHash h1(1);
    vector<IHashfunction*> hashFuncs = { &h1 };
    FileData fd("data/bloom.dat", "data/urls.txt");

    BloomFilter filter1(size, hashFuncs, hashFuncs.size(), &fd);
    string url = "example.com";
    filter1.updateArray(url);

    fd.saveBitArray(filter1.getBitArray(), filter1.getSize());

    BloomFilter filter2(size, hashFuncs, hashFuncs.size(), &fd);
    EXPECT_TRUE(filter2.mightContain(url));
}

TEST(TESTBloomFilter, MightContain) {
    filesystem::remove("data/urls.txt");
    filesystem::remove("data/bloom.dat");

    int size = 8;
    vector<IHashfunction*> hashFuncs = { new StdHash(1) };
    IData* data = new FileData("data/bloom.dat", "data/urls.txt");

    BloomFilter bf(size, hashFuncs, hashFuncs.size(), data);
    string url = "www.test.com";
    bf.updateArray(url);

    EXPECT_TRUE(bf.mightContain(url));

    delete hashFuncs[0];
    delete data;
}

TEST(TESTBloomFilter, FalsePositive) {
    filesystem::remove("data/urls.txt");
    filesystem::remove("data/bloom.dat");

    int size = 8;
    vector<IHashfunction*> hashFuncs = { new StdHash(1) };
    IData* data = new FileData("data/bloom.dat", "data/urls.txt");

    BloomFilter bf(size, hashFuncs, hashFuncs.size(), data);
    string url = "www.falsepositive.com";
    bf.updateArray(url);

    EXPECT_TRUE(bf.mightContain(url));    // might return true 
    EXPECT_FALSE(bf.inList(url));         // but not in actual list
    EXPECT_FALSE(data->urlExists(url));   // confirm its not saved

    delete hashFuncs[0];
    delete data;
}

TEST(TESTBloomFilter, TruePositive) {
    filesystem::remove("data/urls.txt");
    filesystem::remove("data/bloom.dat");

    int size = 8;
    vector<IHashfunction*> hashFuncs = { new StdHash(1) };
    IData* data = new FileData("data/bloom.dat", "data/urls.txt");

    BloomFilter bf(size, hashFuncs, hashFuncs.size(), data);
    string url = "www.truepositive.com";

    data->addUrl(url);       // add manually to file
    bf.updateArray(url);     // update filter

    EXPECT_TRUE(bf.inList(url));  // should be true

    delete hashFuncs[0];
    delete data;

    filesystem::remove("data/urls.txt");
    filesystem::remove("data/bloom.dat");
}


// re adding of url doesnt change the bloom filter array
TEST(TESTBloomFilter, DuplicateInsertDoesNotChangeFilter) {
    filesystem::remove("data/urls.txt");
    filesystem::remove("data/bloom.dat");

    int size = 8;
    vector<IHashfunction*> hashFuncs = { new StdHash(1) };
    IData* data = new FileData("data/bloom.dat", "data/urls.txt");

    BloomFilter bf(size, hashFuncs, hashFuncs.size(), data);
    string url = "www.duplicate.com";
    bf.updateArray(url);
    const int* original = bf.getBitArray(); //original array

    bf.updateArray(url); // add again
    const int* afterDuplicate = bf.getBitArray();

    for (int i = 0; i < size; ++i) {
        EXPECT_EQ(original[i], afterDuplicate[i]);
    }

    delete hashFuncs[0];
    delete data;
    filesystem::remove("data/urls.txt");
    filesystem::remove("data/bloom.dat");
}
