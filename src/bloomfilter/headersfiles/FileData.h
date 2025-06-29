#ifndef FILEDATA_H
#define FILEDATA_H

#include <string>
#include "IData.h"
#include <fstream>
#include <unordered_set>


using namespace std;

class FileData : public IData {
private:
    string m_bitArrayPath;   // "data/bitArray.txt"
    string m_urlListPath;    // "data/urlList.txt"
    unordered_set<string> m_urlsSet;


public:
    // constructor takes file paths for the bit array and the url list path,if they dont exits creates them
    FileData(const string& bitArrayPath, const string& urlListPath);

    // save the bit array to *the file*
    void saveBitArray(const int* bitArray, int size) const override;

    // load the bit array from file into the *bloom filter*
    void loadBitArray(int* bitArray, int size) const override;
    
    // checks if array is equal to the saved one
    bool isEqual(int* bitArray, int size) const;

    // add url to the file (the black list)
    void addUrl(const string& url) override;

    //delete url from list
    void deleteUrl(const string& url) override;

    // Check if a url exists in the blacklist (search line by line)
    bool urlExists(const string& url) const override;
};

#endif // FILEDATA_H